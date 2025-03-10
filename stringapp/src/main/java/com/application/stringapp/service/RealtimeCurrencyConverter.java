package com.application.stringapp.service;

import com.application.stringapp.dto.CurrencyConversionRequestDTO;
import com.application.stringapp.dto.CurrencyConversionResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class RealtimeCurrencyConverter {

    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest";
    private final RestTemplate restTemplate;

    public RealtimeCurrencyConverter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CurrencyConversionResponseDTO convertCurrency(CurrencyConversionRequestDTO request) {
        validateRequest(request);

        // Construct the API URL
        String url = String.format("%s/%s", API_URL, request.getFromCurrency().toUpperCase());

        try {
            // Call API and fetch response
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("rates")) {
                throw new RuntimeException("Invalid response from currency API.");
            }

            // Extract response data
            Map<String, Object> rates = (Map<String, Object>) response.get("rates");
            String timestamp = (String) response.get("date");
            
            String targetCurrency = request.getToCurrency().toUpperCase();
            if (!rates.containsKey(targetCurrency)) {
                throw new IllegalArgumentException("Invalid target currency: " + targetCurrency);
            }

            // Convert the exchange rate to BigDecimal
            BigDecimal exchangeRate = new BigDecimal(rates.get(targetCurrency).toString());
            
            // Calculate the converted amount with proper rounding
            BigDecimal convertedAmount = request.getAmount()
                    .multiply(exchangeRate)
                    .setScale(2, RoundingMode.HALF_UP);

            // Create and return the response
            return new CurrencyConversionResponseDTO(
                    request.getFromCurrency().toUpperCase(),
                    targetCurrency,
                    request.getAmount(),
                    convertedAmount,
                    exchangeRate,
                    timestamp
            );

        } catch (Exception e) {
            throw new RuntimeException("Error fetching exchange rate: " + e.getMessage(), e);
        }
    }

    private void validateRequest(CurrencyConversionRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }
        
        if (request.getFromCurrency() == null || request.getFromCurrency().trim().isEmpty()) {
            throw new IllegalArgumentException("Source currency is required.");
        }
        
        if (request.getToCurrency() == null || request.getToCurrency().trim().isEmpty()) {
            throw new IllegalArgumentException("Target currency is required.");
        }
        
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
package com.application.stringapp.service;

import com.application.stringapp.dto.CurrencyConversionRequestDTO;
import com.application.stringapp.dto.CurrencyConversionResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class RealtimeCurrencyConverter {

    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest";
    private final RestTemplate restTemplate;

    public RealtimeCurrencyConverter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CurrencyConversionResponseDTO convertCurrency(CurrencyConversionRequestDTO request) {
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        // Corrected API URL construction
        String url = String.format("%s/%s", API_URL, request.getFromCurrency());

        try {
            // Call API and fetch response
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("rates")) {
                throw new RuntimeException("Invalid response from currency API.");
            }

            Map<String, BigDecimal> rates = (Map<String, BigDecimal>) response.get("rates");
            if (!rates.containsKey(request.getToCurrency())) {
                throw new IllegalArgumentException("Invalid target currency: " + request.getToCurrency());
            }

            BigDecimal exchangeRate = rates.get(request.getToCurrency());
            BigDecimal convertedAmount = request.getAmount().multiply(exchangeRate);

            return new CurrencyConversionResponseDTO(
                    request.getFromCurrency(),
                    request.getToCurrency(),
                    request.getAmount(),
                    convertedAmount
            );

        } catch (Exception e) {
            throw new RuntimeException("Error fetching exchange rate: " + e.getMessage());
        }
    }
}
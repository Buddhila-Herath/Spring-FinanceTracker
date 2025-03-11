package com.application.stringapp;

import com.application.stringapp.dto.CurrencyConversionRequestDTO;
import com.application.stringapp.dto.CurrencyConversionResponseDTO;
import com.application.stringapp.service.RealtimeCurrencyConverter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RealtimeCurrencyConverterTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private RealtimeCurrencyConverter currencyConverter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void convertCurrency_Success() {
        // Arrange
        CurrencyConversionRequestDTO request = new CurrencyConversionRequestDTO("USD", "EUR", new BigDecimal("100"));
        String url = "https://api.exchangerate-api.com/v4/latest/USD";
        
        Map<String, Object> mockResponse = new HashMap<>();
        Map<String, Object> rates = new HashMap<>();
        rates.put("EUR", 0.85);
        mockResponse.put("rates", rates);
        mockResponse.put("date", "2025-03-11");
        
        when(restTemplate.getForObject(url, Map.class)).thenReturn(mockResponse);

        // Act
        CurrencyConversionResponseDTO response = currencyConverter.convertCurrency(request);

        // Assert
        assertNotNull(response);
        assertEquals("USD", response.getFromCurrency());
        assertEquals("EUR", response.getToCurrency());
        assertEquals(new BigDecimal("85.00"), response.getConvertedAmount());
        assertEquals(new BigDecimal("0.85"), response.getExchangeRate());
        assertEquals("2025-03-11", response.getTimestamp());
    }

    @Test
    void convertCurrency_InvalidTargetCurrency() {
        // Arrange
        CurrencyConversionRequestDTO request = new CurrencyConversionRequestDTO("USD", "INVALID", new BigDecimal("100"));
        String url = "https://api.exchangerate-api.com/v4/latest/USD";
        
        Map<String, Object> mockResponse = new HashMap<>();
        Map<String, Object> rates = new HashMap<>();
        rates.put("EUR", 0.85);
        mockResponse.put("rates", rates);
        mockResponse.put("date", "2025-03-11");
        
        when(restTemplate.getForObject(url, Map.class)).thenReturn(mockResponse);

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            currencyConverter.convertCurrency(request);
        });
        
        assertEquals("Invalid target currency: INVALID", exception.getMessage());
    }

    @Test
    void convertCurrency_InvalidApiResponse() {
        // Arrange
        CurrencyConversionRequestDTO request = new CurrencyConversionRequestDTO("USD", "EUR", new BigDecimal("100"));
        String url = "https://api.exchangerate-api.com/v4/latest/USD";
        
        when(restTemplate.getForObject(url, Map.class)).thenReturn(null);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            currencyConverter.convertCurrency(request);
        });
        
        assertEquals("Invalid response from currency API.", exception.getMessage());
    }
}

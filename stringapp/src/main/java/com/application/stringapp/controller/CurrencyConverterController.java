package com.application.stringapp.controller;

import com.application.stringapp.dto.CurrencyConversionRequestDTO;
import com.application.stringapp.dto.CurrencyConversionResponseDTO;
import com.application.stringapp.service.RealtimeCurrencyConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/currency")
public class CurrencyConverterController {

    private final RealtimeCurrencyConverter currencyConverter;

    public CurrencyConverterController(RealtimeCurrencyConverter currencyConverter) {
        this.currencyConverter = currencyConverter;
    }

    @PostMapping("/convert")
    public ResponseEntity<CurrencyConversionResponseDTO> convertCurrency(@RequestBody CurrencyConversionRequestDTO request) {
        CurrencyConversionResponseDTO response = currencyConverter.convertCurrency(request);
        return ResponseEntity.ok(response);
    }
}

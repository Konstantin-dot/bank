package com.example.bank.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

public class MockExchangeRateService implements ExchangeRateService {

    @Override
    public Map<String, BigDecimal> latest(String base) {
        Map<String, BigDecimal> m = new TreeMap<>();

        // курсы валют
        m.put("USD", new BigDecimal("0.011"));
        m.put("EUR", new BigDecimal("0.010"));
        m.put("KZT", new BigDecimal("5.0"));
        m.put("CNY", new BigDecimal("0.079"));

        return m;
    }
}

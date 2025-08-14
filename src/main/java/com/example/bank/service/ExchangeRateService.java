package com.example.bank.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

public interface ExchangeRateService {
    Map<String, BigDecimal> latest(String base) throws IOException, InterruptedException;
}

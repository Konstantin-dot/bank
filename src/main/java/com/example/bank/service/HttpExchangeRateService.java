package com.example.bank.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class HttpExchangeRateService implements ExchangeRateService {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper om = new ObjectMapper();

    @Override
    public Map<String, BigDecimal> latest(String base) throws IOException, InterruptedException {
        String url = "https://api.exchangerate.host/latest?base=" + base;
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IOException("HTTP " + res.statusCode());
        JsonNode root = om.readTree(res.body());
        JsonNode rates = root.get("rates");
        Map<String, BigDecimal> map = new TreeMap<>();
        rates.fields().forEachRemaining(e -> map.put(e.getKey(), e.getValue().decimalValue()));
        return map;
    }
}

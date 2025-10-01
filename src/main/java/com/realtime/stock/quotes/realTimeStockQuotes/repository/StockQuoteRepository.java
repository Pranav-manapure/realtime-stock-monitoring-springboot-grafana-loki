package com.realtime.stock.quotes.realTimeStockQuotes.repository;

import com.realtime.stock.quotes.realTimeStockQuotes.model.StockQuote;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Repository
public class StockQuoteRepository {

    private static final Logger logger = LoggerFactory.getLogger(StockQuoteRepository.class);

    private final String apiUrl = "https://www.alphavantage.co/query?function=TIME_SERIES_DAILY&symbol={symbol}&outputsize=full&apikey={apikey}";

    public StockQuote getStockQuote(String symbol, String apiKey) {
        logger.info("Requesting stock data for symbol={} from AlphaVantage API", symbol);

        RestTemplate restTemplate = new RestTemplate();

        // Create a map to hold the URL parameters
        Map<String, String> params = new HashMap<>();
        params.put("symbol", symbol);
        params.put("apikey", apiKey);

        ResponseEntity<Map<String, Object>> response = null;
        try {
            response = restTemplate.exchange(apiUrl, HttpMethod.GET, null,
                    new ParameterizedTypeReference<Map<String, Object>>() {}, params);
            logger.debug("API response received successfully for symbol={}", symbol);
        } catch (Exception ex) {
            logger.error("Error while fetching stock data for symbol={}. Message={}", symbol, ex.getMessage(), ex);
            return null;
        }

        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null || responseBody.isEmpty()) {
            logger.warn("Empty or null response body for symbol={}", symbol);
            return null;
        }

        Map<String, Object> timeSeries = (Map<String, Object>) responseBody.get("Time Series (Daily)");
        if (timeSeries != null) {
            String latestDate = (String) timeSeries.keySet().toArray()[0];
            Map<String, String> latestData = (Map<String, String>) timeSeries.get(latestDate);

            StockQuote stockQuote = new StockQuote();
            stockQuote.setSymbol(symbol);
            stockQuote.setTimestamp(latestDate);
            stockQuote.setOpen(latestData.get("1. open"));
            stockQuote.setHigh(latestData.get("2. high"));
            stockQuote.setLow(latestData.get("3. low"));
            stockQuote.setClose(latestData.get("4. close"));
            stockQuote.setVolume(latestData.get("5. volume"));

            logger.info("Successfully created StockQuote object for symbol={} on date={}", symbol, latestDate);
            logger.debug("StockQuote details: {}", stockQuote);

            return stockQuote;
        }
        logger.warn("No 'Time Series (Daily)' data found in API response for symbol={}", symbol);
        return null;
    }
}

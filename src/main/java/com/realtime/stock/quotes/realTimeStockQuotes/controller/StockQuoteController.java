package com.realtime.stock.quotes.realTimeStockQuotes.controller;

import com.realtime.stock.quotes.realTimeStockQuotes.model.StockQuote;
import com.realtime.stock.quotes.realTimeStockQuotes.service.StockQuoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-quotes")
public class StockQuoteController {

    private static final Logger logger = LoggerFactory.getLogger(StockQuoteController.class);

    private final StockQuoteService stockQuoteService;

    @Autowired
    public StockQuoteController(StockQuoteService stockQuoteService) {
        this.stockQuoteService = stockQuoteService;
    }

    @GetMapping("/quote/{symbol}")
    public StockQuote getStockQuote(@PathVariable String symbol) {
        logger.info("Received request for symbol: {}", symbol);
        try {
            StockQuote quote = stockQuoteService.getQuoteBySymbol(symbol, "PZ9ULXW0U93AOF6I");
            if (quote == null) {
                logger.warn("No quote returned for symbol {}", symbol);
            } else {
                logger.debug("Fetched quote: {}", quote);
            }
            // System.out.println("xxxxxxxxxxx:: "+quote);
            return quote;
        } catch (Exception ex) {
            logger.error("Error fetching quote for symbol {}: {}", symbol, ex.getMessage(), ex);
            throw ex;
        }
    }

    @GetMapping("/batch-quotes")
    public ResponseEntity<List<StockQuote>> getBatchQuotesBySymbols(@RequestParam List<String> symbols) {
        logger.info("Received batch request for symbols: {}", symbols);
        List<StockQuote> stockQuotes = stockQuoteService.getBatchQuotesBySymbols(symbols.toArray(new String[0]), "PZ9ULXW0U93AOF6I");
        logger.info("Batch fetch completed. savedCount={}", stockQuotes.size());
        return ResponseEntity.ok(stockQuotes);
    }
}

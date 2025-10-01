package com.realtime.stock.quotes.realTimeStockQuotes.service;

import com.realtime.stock.quotes.realTimeStockQuotes.model.StockQuote;
import com.realtime.stock.quotes.realTimeStockQuotes.repository.StockQuoteRepository;
import com.realtime.stock.quotes.realTimeStockQuotes.repository.StockQuoteJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Service
public class StockQuoteService {

    private static final Logger logger = LoggerFactory.getLogger(StockQuoteService.class);

    private final StockQuoteRepository stockQuoteRepository;
    private final StockQuoteJpaRepository stockQuoteJpaRepository;

    @Autowired
    public StockQuoteService(StockQuoteRepository stockQuoteRepository,
                             StockQuoteJpaRepository stockQuoteJpaRepository) {
        this.stockQuoteRepository = stockQuoteRepository;
        this.stockQuoteJpaRepository = stockQuoteJpaRepository;
    }

    /**
     * Fetch a single stock quote by symbol and save it to the database.
     */
    public StockQuote getQuoteBySymbol(String symbol, String apiKey) {
        logger.info("Fetching stock quote for symbol: {}", symbol);

        StockQuote stockQuote = stockQuoteRepository.getStockQuote(symbol, apiKey);

        if (stockQuote != null) {
            logger.debug("Fetched quote: {}", stockQuote);

            boolean exists = stockQuoteJpaRepository.existsBySymbolAndTimestamp(
                    stockQuote.getSymbol(), stockQuote.getTimestamp());

            if (!exists) {
                stockQuoteJpaRepository.save(stockQuote);
                logger.info("Saved new quote for symbol={} at timestamp={}",
                        stockQuote.getSymbol(), stockQuote.getTimestamp());
            } else {
                logger.warn("Duplicate entry detected for symbol={} at timestamp={}",
                        stockQuote.getSymbol(), stockQuote.getTimestamp());
            }
        } else {
            logger.warn("No quote returned for symbol {}", symbol);
        }

//        System.out.println("yyyyyyyyyyy "+ stockQuote);
        return stockQuote;
    }

    /**
     * Fetch multiple stock quotes for a batch of symbols and save them to the database.
     */
    public List<StockQuote> getBatchQuotesBySymbols(String[] symbols, String apiKey) {
        logger.info("Fetching batch quotes for {} symbols", symbols.length);

        List<StockQuote> savedQuotes = new ArrayList<>();

        for (String symbol : symbols) {
            logger.debug("Processing symbol {}", symbol);

            StockQuote stockQuote = stockQuoteRepository.getStockQuote(symbol, apiKey);

            if (stockQuote != null) {
                boolean exists = stockQuoteJpaRepository.existsBySymbolAndTimestamp(
                        stockQuote.getSymbol(), stockQuote.getTimestamp());

                if (!exists) {
                    stockQuoteJpaRepository.save(stockQuote);
                    savedQuotes.add(stockQuote);
                    logger.info("Saved new quote for symbol={} at timestamp={}",
                            stockQuote.getSymbol(), stockQuote.getTimestamp());
                } else {
                    logger.warn("Duplicate entry skipped for symbol={} at timestamp={}",
                            stockQuote.getSymbol(), stockQuote.getTimestamp());
                }
            } else {
                logger.warn("No quote returned for symbol {}", symbol);
            }
        }

        logger.info("Batch processing complete. Saved {} quotes.", savedQuotes.size());
        return savedQuotes;
    }
}

package com.realtime.stock.quotes.realTimeStockQuotes.model;

import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entity
@Table(name = "stock_quotes")
public class StockQuote {

    private static final Logger logger = LoggerFactory.getLogger(StockQuote.class);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String symbol;

    private String open;
    private String high;
    private String low;
    private String close;
    private String volume;
    private String timestamp;

    // Getters and setters

    public Long getId() {
        logger.debug("Getting ID: {}", id);
        return id;
    }

    public void setId(Long id) {
        logger.debug("Setting ID: {}", id);
        this.id = id;
    }

    public String getSymbol() {
        logger.debug("Getting symbol: {}", symbol);
        return symbol;
    }

    public void setSymbol(String symbol) {
        logger.info("Setting symbol: {}", symbol);
        this.symbol = symbol;
    }

    public String getOpen() {
        logger.debug("Getting open price: {}", open);
        return open;
    }

    public void setOpen(String open) {
        logger.info("Setting open price: {}", open);
        this.open = open;
    }

    public String getHigh() {
        logger.debug("Getting high price: {}", high);
        return high;
    }

    public void setHigh(String high) {
        logger.info("Setting high price: {}", high);
        this.high = high;
    }

    public String getLow() {
        logger.debug("Getting low price: {}", low);
        return low;
    }

    public void setLow(String low) {
        logger.info("Setting low price: {}", low);
        this.low = low;
    }

    public String getClose() {
        logger.debug("Getting close price: {}", close);
        return close;
    }

    public void setClose(String close) {
        logger.info("Setting close price: {}", close);
        this.close = close;
    }

    public String getVolume() {
        logger.debug("Getting volume: {}", volume);
        return volume;
    }

    public void setVolume(String volume) {
        logger.info("Setting volume: {}", volume);
        this.volume = volume;
    }

    public String getTimestamp() {
        logger.debug("Getting timestamp: {}", timestamp);
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        logger.info("Setting timestamp: {}", timestamp);
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        logger.trace("Converting StockQuote to String for symbol: {}", symbol);
        return "StockQuote{" +
                "id=" + id +
                ", symbol='" + symbol + '\'' +
                ", open='" + open + '\'' +
                ", high='" + high + '\'' +
                ", low='" + low + '\'' +
                ", close='" + close + '\'' +
                ", volume='" + volume + '\'' +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}

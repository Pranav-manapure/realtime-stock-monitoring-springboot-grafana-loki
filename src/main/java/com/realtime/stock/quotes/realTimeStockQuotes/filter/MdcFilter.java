package com.realtime.stock.quotes.realTimeStockQuotes.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component // Marks this class as a Spring-managed bean so it can be auto-detected and applied as a filter
public class MdcFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Generate a unique ID for each request to track logs across the request lifecycle
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId); // Store requestId in MDC (Mapped Diagnostic Context) for logging

        // Try to extract stock symbol from the request (query param or path)
        String symbol = request.getParameter("symbol"); // Check if symbol is present in query parameters

        if (symbol == null) {
            // If not in query, try to extract from the URI path (e.g., /quote/AAPL)
            String uri = request.getRequestURI();
            if (uri != null && uri.contains("/quote/")) {
                // Get the substring after "/quote/"
                symbol = uri.substring(uri.indexOf("/quote/") + "/quote/".length());

                // Remove any extra path segments after the symbol
                int idx = symbol.indexOf('/');
                if (idx > 0) symbol = symbol.substring(0, idx);
            }
        }

        // If a valid symbol is found, add it to MDC for logging purposes
        if (symbol != null && !symbol.isBlank()) {
            MDC.put("symbol", symbol);
        }

        try {
            // Continue the filter chain (pass request and response to next filter/controller)
            filterChain.doFilter(request, response);
        } finally {
            // Clear MDC to avoid memory leaks or data leakage between requests
            MDC.clear();
        }
    }
}

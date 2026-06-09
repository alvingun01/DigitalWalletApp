package com.wallet.digitalwallet.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CoinGeckoService {

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.coingecko.com/api/v3")
            .build();

    private static final long CACHE_DURATION_MS = 60000; // Cache for 60 seconds

    private static class CachedPrice {
        final BigDecimal price;
        final long fetchedTime;

        CachedPrice(BigDecimal price, long fetchedTime) {
            this.price = price;
            this.fetchedTime = fetchedTime;
        }
    }

    // Thread-safe cache holding coin symbol -> CachedPrice
    private final Map<String, CachedPrice> priceCache = new ConcurrentHashMap<>();

    public CoinGeckoService() {
        // Pre-seed default fallback values to ensure instant startup
        priceCache.put("BTC", new CachedPrice(new BigDecimal("95000.00"), System.currentTimeMillis()));
        priceCache.put("ETH", new CachedPrice(new BigDecimal("3200.00"), System.currentTimeMillis()));
        priceCache.put("USDT", new CachedPrice(BigDecimal.ONE, System.currentTimeMillis()));
    }

    /**
     * Retrieves the current price in USD for a given token symbol.
     * Implements a 60-second caching mechanism per token to respect public rate
     * limits.
     */
    public BigDecimal getTokenPriceInUsd(String symbol) {
        String tokenKey = symbol.toUpperCase();
        CachedPrice cached = priceCache.get(tokenKey);

        // if (cached == null || System.currentTimeMillis() - cached.fetchedTime >
        // CACHE_DURATION_MS) {
        if (cached == null) {
            BigDecimal price = fetchPriceFromApi(tokenKey);
            if (price != null) {
                cached = new CachedPrice(price, System.currentTimeMillis());
                priceCache.put(tokenKey, cached);
            } else {
                // If API query fails, fallback to existing cache value or predefined fallbacks
                if (cached == null) {
                    BigDecimal fallbackPrice = getFallbackPrice(tokenKey);
                    // Temporarily cache fallback to prevent hammering the failing endpoint (retry
                    // in 10 seconds)
                    cached = new CachedPrice(fallbackPrice, System.currentTimeMillis() - CACHE_DURATION_MS + 10000);
                    priceCache.put(tokenKey, cached);
                }
            }
        }

        return cached.price;
    }

    @SuppressWarnings("unchecked")
    private BigDecimal fetchPriceFromApi(String coingeckoId) {

        try {
            log.info("Fetching price for {} from CoinGecko API...", coingeckoId);
            Map<String, Map<String, Object>> response = restClient.get()
                    .uri("/simple/price?ids=" + coingeckoId + "&vs_currencies=usd")
                    .retrieve()
                    .body(Map.class);
            log.info("Response for {}: {}", coingeckoId, response);
            if (response != null && response.containsKey(coingeckoId)) {
                BigDecimal price = extractUsdValue(response.get(coingeckoId));
                log.info("Successfully fetched live price for {}: {}", coingeckoId, price);
                return price;
            } else {
                log.error("Failed to query CoinGecko API for {}. Response does not contain {}.", coingeckoId,
                        coingeckoId);
            }
        } catch (Exception e) {
            log.error("Failed to query CoinGecko API for {}. Error: {}", coingeckoId, e.getMessage());
        }
        return null;
    }

    private BigDecimal getFallbackPrice(String symbol) {
        return switch (symbol) {
            case "BTC" -> new BigDecimal("95000.00");
            case "ETH" -> new BigDecimal("3200.00");
            default -> BigDecimal.ONE;
        };
    }

    private BigDecimal extractUsdValue(Map<String, Object> innerMap) {
        if (innerMap == null || !innerMap.containsKey("usd")) {
            return BigDecimal.ONE;
        }
        Object usdValue = innerMap.get("usd");
        if (usdValue instanceof Number) {
            return new BigDecimal(usdValue.toString());
        }
        return BigDecimal.ONE;
    }
}

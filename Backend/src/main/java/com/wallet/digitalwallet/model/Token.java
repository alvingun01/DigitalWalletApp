package com.wallet.digitalwallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String symbol; // e.g. "BTC", "ETH", "USDT"

    @Column(nullable = false)
    private String name; // e.g. "Bitcoin", "Ethereum"

    @Column(unique = true, nullable = false)
    private String tokenId; // CoinGecko ID, e.g. "bitcoin", "ethereum"

    @Column(nullable = false)
    private Integer decimals; // e.g. 18 for ETH, 8 for BTC

    @Column(precision = 18, scale = 4, nullable = false)
    private BigDecimal mockUsdPrice; // simulated current price in USD
}

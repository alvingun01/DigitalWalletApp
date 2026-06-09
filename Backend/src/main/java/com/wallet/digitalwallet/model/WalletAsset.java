package com.wallet.digitalwallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "wallet_assets", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"wallet_id", "token_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WalletAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @ManyToOne(optional = false)
    @JoinColumn(name = "token_id", nullable = false)
    private Token token;

    @Column(precision = 36, scale = 18, nullable = false)
    private BigDecimal balance; // high-precision coin balance

    private LocalDateTime lastUpdated;
}

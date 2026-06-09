package com.wallet.digitalwallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String sourceAddress; // public address of sender (null for deposits)
    private String targetAddress; // public address of recipient (null for withdrawals)

    @ManyToOne(optional = false)
    @JoinColumn(name = "token_id", nullable = false)
    private Token token;

    @Column(precision = 36, scale = 18, nullable = false)
    private BigDecimal amount;

    @Column(precision = 36, scale = 18, nullable = false)
    private BigDecimal networkFee; // transaction fee (gas)

    @Column(unique = true, nullable = false)
    private String txHash; // simulated transaction hash

    @Column(nullable = false)
    private String transactionType; // e.g. "DEPOSIT", "WITHDRAWAL", "TRANSFER"

    @Column(nullable = false)
    private String status; // e.g. "SUCCESS", "FAILED"

    @Column(nullable = false)
    private LocalDateTime timestamp;
}

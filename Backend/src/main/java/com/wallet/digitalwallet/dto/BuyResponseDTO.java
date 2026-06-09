package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;

public record BuyResponseDTO(
    String txHash,
    String tokenSymbol,
    BigDecimal amount,
    BigDecimal priceAtBuy,
    BigDecimal usdAmount
) {}

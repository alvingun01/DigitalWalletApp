package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;

public record SellResponseDTO(
    String txHash,
    String tokenSymbol,
    BigDecimal amount,
    BigDecimal priceAtSell,
    BigDecimal usdAmount
) {}

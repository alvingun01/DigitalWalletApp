package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;

public record AssetBalanceDTO(
    String symbol,
    String name,
    BigDecimal balance,
    BigDecimal mockUsdPrice,
    BigDecimal usdValue
) {}

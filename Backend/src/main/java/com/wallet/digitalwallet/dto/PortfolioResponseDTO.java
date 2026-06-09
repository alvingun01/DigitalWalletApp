package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioResponseDTO(
    String publicAddress,
    List<AssetBalanceDTO> assets,
    BigDecimal totalUsdValue
) {}

package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;

public record TransferResponseDTO(
    String txHash,
    String sourceAddress,
    String targetAddress,
    String tokenSymbol,
    BigDecimal amount,
    BigDecimal networkFee,
    String status
) {}

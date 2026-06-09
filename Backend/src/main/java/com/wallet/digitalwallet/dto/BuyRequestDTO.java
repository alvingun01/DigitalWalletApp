package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BuyRequestDTO(
        @NotBlank(message = "Token symbol is required") String tokenSymbol,
        String tokenId,

        @NotNull(message = "USD amount is required") @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal usdAmount) {
}

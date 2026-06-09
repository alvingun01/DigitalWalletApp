package com.wallet.digitalwallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record SellRequestDTO(
        @NotBlank(message = "Token symbol is required") String tokenSymbol,
        String tokenId,

        @NotNull(message = "Amount is required") @DecimalMin(value = "0.00000001", message = "Amount must be greater than zero") BigDecimal amount) {
}

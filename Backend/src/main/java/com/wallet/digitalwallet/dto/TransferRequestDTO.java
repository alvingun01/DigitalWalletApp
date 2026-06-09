package com.wallet.digitalwallet.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransferRequestDTO(
    @NotBlank(message = "Recipient address or username is required")
    String recipient,

    @NotBlank(message = "Token symbol is required")
    String tokenSymbol,

    @NotNull(message = "Transfer amount is required")
    @DecimalMin(value = "0.000000000000000001", message = "Amount must be greater than zero")
    BigDecimal amount
) {}

package com.wallet.digitalwallet.dto;

public record WalletResponseDTO(
    String walletId,
    String publicAddress,
    double balance,
    String message
) {}

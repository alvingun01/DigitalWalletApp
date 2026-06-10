package com.wallet.digitalwallet.dto;

import com.wallet.digitalwallet.model.Transaction;
import java.util.List;

public record TransactionsResponseDTO(List<Transaction> transactions) {
}

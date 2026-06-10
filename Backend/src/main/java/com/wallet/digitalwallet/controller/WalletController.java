package com.wallet.digitalwallet.controller;

import com.wallet.digitalwallet.dto.BuyRequestDTO;
import com.wallet.digitalwallet.dto.BuyResponseDTO;
import com.wallet.digitalwallet.dto.PortfolioResponseDTO;
import com.wallet.digitalwallet.dto.SellRequestDTO;
import com.wallet.digitalwallet.dto.SellResponseDTO;
import com.wallet.digitalwallet.dto.TransactionsResponseDTO;
import com.wallet.digitalwallet.dto.TransferRequestDTO;
import com.wallet.digitalwallet.dto.TransferResponseDTO;
import com.wallet.digitalwallet.model.User;
import com.wallet.digitalwallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    /**
     * Retrieves the authenticated user's Web3 cryptocurrency portfolio, containing
     * token balances (BTC, ETH, USDT) and live simulated USD valuations.
     */
    @GetMapping("/portfolio")
    public ResponseEntity<PortfolioResponseDTO> getPortfolio(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        System.out.println("Request for portfolio from " + currentUser.getUsername());
        PortfolioResponseDTO portfolio = walletService.getPortfolio(currentUser);
        return ResponseEntity.ok(portfolio);
    }

    /**
     * Safely executes an atomic peer-to-peer transfer of digital assets.
     * Pessimistic row locking is acquired during database updates to prevent
     * double-spending.
     */
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponseDTO> transfer(@AuthenticationPrincipal User currentUser,
            @Valid @RequestBody TransferRequestDTO request) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        TransferResponseDTO response = walletService.transferTokens(currentUser, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/buy")
    public ResponseEntity<BuyResponseDTO> buy(@AuthenticationPrincipal User currentUser,
            @Valid @RequestBody BuyRequestDTO request) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        BuyResponseDTO response = walletService.buyCoins(currentUser, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sell")
    public ResponseEntity<SellResponseDTO> sell(@AuthenticationPrincipal User currentUser,
            @Valid @RequestBody SellRequestDTO request) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        SellResponseDTO response = walletService.sellCoins(currentUser, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transactions")
    public ResponseEntity<TransactionsResponseDTO> getTransactions(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(walletService.getAllTransactions(currentUser));
    }
}

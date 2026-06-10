package com.wallet.digitalwallet.service;

import com.wallet.digitalwallet.dto.*;
import com.wallet.digitalwallet.exception.WalletException;
import com.wallet.digitalwallet.model.*;
import com.wallet.digitalwallet.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TokenRepository tokenRepository;
    private final WalletAssetRepository walletAssetRepository;
    private final TransactionRepository transactionRepository;
    private final CoinGeckoService coinGeckoService;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Initializes a Wallet for a new User and gives them a welcome airdrop of BTC,
     * ETH, and USDT.
     */
    @Transactional
    public Wallet createWallet(User user) {
        if (walletRepository.findByUser(user).isPresent()) {
            throw new WalletException("User already owns a wallet");
        }

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setPublicAddress(generateCryptoAddress());
        wallet.setCreatedAt(LocalDateTime.now());
        wallet = walletRepository.save(wallet);

        // Airdrop starting balances
        initializeTokenBalances(wallet);

        return wallet;
    }

    @Transactional
    public BuyResponseDTO buyCoins(User user, BuyRequestDTO request) {
        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new WalletException("User does not own a wallet"));
        Token token = tokenRepository.findByTokenId(request.tokenId())
                .orElseGet(() -> {
                    String symbol = request.tokenSymbol().toUpperCase();
                    BigDecimal initialPrice = coinGeckoService.getTokenPriceInUsd(symbol);
                    return tokenRepository.save(new Token(null, symbol, symbol, request.tokenId(), 18, initialPrice));
                });
        BigDecimal livePrice = coinGeckoService.getTokenPriceInUsd(token.getTokenId());
        BigDecimal amountToBuy = request.usdAmount().divide(livePrice, token.getDecimals(),
                java.math.RoundingMode.DOWN);
        WalletAsset walletAsset = getOrCreateAssetForLocking(wallet, token);
        walletAsset.setBalance(walletAsset.getBalance().add(amountToBuy));
        walletAsset.setLastUpdated(LocalDateTime.now());
        walletAssetRepository.save(walletAsset);
        String txHash = "0x" + generateRandomHex(64);
        Transaction tx = new Transaction();
        tx.setSourceAddress(null); // Deposits/Buys do not have an on-chain source address
        tx.setTargetAddress(wallet.getPublicAddress());
        tx.setToken(token);
        tx.setAmount(amountToBuy);
        tx.setNetworkFee(BigDecimal.ZERO);
        tx.setTxHash(txHash);
        tx.setTransactionType("BUY");
        tx.setStatus("SUCCESS");
        tx.setTimestamp(LocalDateTime.now());
        transactionRepository.save(tx);

        return new BuyResponseDTO(
                txHash,
                token.getSymbol(),
                amountToBuy,
                livePrice,
                request.usdAmount());
    }

    @Transactional
    public SellResponseDTO sellCoins(User user, SellRequestDTO request) {
        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new WalletException("User does not own a wallet"));
        Token token = tokenRepository.findBySymbol(request.tokenSymbol().toUpperCase())
                .orElseThrow(() -> new WalletException("Token not found: " + request.tokenSymbol()));
        BigDecimal livePrice = coinGeckoService.getTokenPriceInUsd(token.getTokenId());

        WalletAsset walletAsset = walletAssetRepository.findByWalletAndTokenForUpdate(wallet, token)
                .orElseThrow(() -> new WalletException("You do not own any " + token.getSymbol()));

        BigDecimal amountToSell = request.amount();
        if (walletAsset.getBalance().compareTo(amountToSell) < 0) {
            throw new WalletException("Insufficient balance of " + token.getSymbol() + " to sell");
        }

        walletAsset.setBalance(walletAsset.getBalance().subtract(amountToSell));
        walletAsset.setLastUpdated(LocalDateTime.now());
        walletAssetRepository.save(walletAsset);

        BigDecimal usdAmount = amountToSell.multiply(livePrice);

        String txHash = "0x" + generateRandomHex(64);
        Transaction tx = new Transaction();
        tx.setSourceAddress(wallet.getPublicAddress());
        tx.setTargetAddress(null);
        tx.setToken(token);
        tx.setAmount(amountToSell);
        tx.setNetworkFee(BigDecimal.ZERO);
        tx.setTxHash(txHash);
        tx.setTransactionType("SELL");
        tx.setStatus("SUCCESS");
        tx.setTimestamp(LocalDateTime.now());
        transactionRepository.save(tx);

        return new SellResponseDTO(
                txHash,
                token.getSymbol(),
                amountToSell,
                livePrice,
                usdAmount);
    }

    public TransactionsResponseDTO getAllTransactions(User user) {
        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new WalletException("User does not own a wallet"));
        List<Transaction> transactions = transactionRepository
                .findByWalletAddress(wallet.getPublicAddress());
        transactions.forEach(t -> {
            if (t.getTransactionType().equals("TRANSFER") && t.getSourceAddress().equals(wallet.getPublicAddress())) {
                t.setTransactionType("TRANSFER OUT");
            } else if (t.getTransactionType().equals("TRANSFER")
                    && t.getTargetAddress().equals(wallet.getPublicAddress())) {
                t.setTransactionType("TRANSFER IN");
            }
        });
        return new TransactionsResponseDTO(transactions);
    }

    /**
     * Compiles the user's multi-coin balance portfolio and computes active USD
     * valuations using the CoinGecko API.
     */
    public PortfolioResponseDTO getPortfolio(User user) {
        Wallet wallet = walletRepository.findByUser(user)
                .orElseGet(() -> createWallet(user)); // Lazy create if missing

        List<WalletAsset> assets = walletAssetRepository.findByWallet(wallet);
        List<AssetBalanceDTO> assetDTOs = new ArrayList<>();
        BigDecimal totalPortfolioValue = BigDecimal.ZERO;

        for (WalletAsset asset : assets) {
            Token token = asset.getToken();
            BigDecimal balance = asset.getBalance();

            // Query fresh live prices from CoinGecko cached service
            BigDecimal livePrice = coinGeckoService.getTokenPriceInUsd(token.getSymbol());

            // USD value = balance * live token price
            BigDecimal usdValue = balance.multiply(livePrice);
            totalPortfolioValue = totalPortfolioValue.add(usdValue);

            assetDTOs.add(new AssetBalanceDTO(
                    token.getSymbol(),
                    token.getName(),
                    balance,
                    livePrice,
                    usdValue));
        }

        return new PortfolioResponseDTO(
                wallet.getPublicAddress(),
                assetDTOs,
                totalPortfolioValue);
    }

    /**
     * Performs a secure atomic transfer of digital assets with pessimistic
     * row-locking to prevent double-spending.
     */
    @Transactional
    public TransferResponseDTO transferTokens(User senderUser, TransferRequestDTO request) {
        Wallet senderWallet = walletRepository.findByUser(senderUser)
                .orElseThrow(() -> new WalletException("Sender wallet not found"));

        // 1. Identify recipient wallet (searchable by public address OR username)
        Wallet recipientWallet = null;
        if (request.recipient().startsWith("0x")) {
            recipientWallet = walletRepository.findByPublicAddress(request.recipient())
                    .orElseThrow(() -> new WalletException("Recipient wallet address not found"));
        } else {
            User recipientUser = userRepository.findByUsername(request.recipient())
                    .orElseThrow(() -> new WalletException("Recipient username not found"));
            recipientWallet = walletRepository.findByUser(recipientUser)
                    .orElseThrow(() -> new WalletException("Recipient wallet not found"));
        }

        if (senderWallet.getId().equals(recipientWallet.getId())) {
            throw new WalletException("Cannot transfer tokens to your own wallet");
        }

        // 2. Fetch the target Token
        Token token = tokenRepository.findBySymbol(request.tokenSymbol().toUpperCase())
                .orElseThrow(() -> new WalletException("Unsupported token: " + request.tokenSymbol()));

        // 3. Prevent Deadlocks: Lock wallet asset records in consistent sorted order of
        // their primary keys
        WalletAsset senderAsset;
        WalletAsset recipientAsset;

        if (senderWallet.getId().compareTo(recipientWallet.getId()) < 0) {
            senderAsset = walletAssetRepository.findByWalletAndTokenForUpdate(senderWallet, token)
                    .orElseThrow(() -> new WalletException("Sender does not hold asset: " + token.getSymbol()));
            recipientAsset = getOrCreateAssetForLocking(recipientWallet, token);
        } else {
            recipientAsset = getOrCreateAssetForLocking(recipientWallet, token);
            senderAsset = walletAssetRepository.findByWalletAndTokenForUpdate(senderWallet, token)
                    .orElseThrow(() -> new WalletException("Sender does not hold asset: " + token.getSymbol()));
        }

        // 4. Validate Balance and Calculate Mock Network Gas Fee (0.1% or a tiny flat
        // rate)
        BigDecimal transferAmount = request.amount();
        BigDecimal networkFee = transferAmount.multiply(new BigDecimal("0.001")); // 0.1% mock gas
        BigDecimal totalRequired = transferAmount.add(networkFee);

        if (senderAsset.getBalance().compareTo(totalRequired) < 0) {
            throw new WalletException(String.format("Insufficient balance. Required: %s %s, Available: %s %s",
                    totalRequired.toPlainString(), token.getSymbol(),
                    senderAsset.getBalance().toPlainString(), token.getSymbol()));
        }

        // 5. Update Balances
        senderAsset.setBalance(senderAsset.getBalance().subtract(totalRequired));
        senderAsset.setLastUpdated(LocalDateTime.now());
        walletAssetRepository.save(senderAsset);

        recipientAsset.setBalance(recipientAsset.getBalance().add(transferAmount));
        recipientAsset.setLastUpdated(LocalDateTime.now());
        walletAssetRepository.save(recipientAsset);

        // 6. Record Transaction Ledger
        String txHash = "0x" + generateRandomHex(64);
        Transaction tx = new Transaction();
        tx.setSourceAddress(senderWallet.getPublicAddress());
        tx.setTargetAddress(recipientWallet.getPublicAddress());
        tx.setToken(token);
        tx.setAmount(transferAmount);
        tx.setNetworkFee(networkFee);
        tx.setTxHash(txHash);
        tx.setTransactionType("TRANSFER");
        tx.setStatus("SUCCESS");
        tx.setTimestamp(LocalDateTime.now());
        transactionRepository.save(tx);

        return new TransferResponseDTO(
                txHash,
                senderWallet.getPublicAddress(),
                recipientWallet.getPublicAddress(),
                token.getSymbol(),
                transferAmount,
                networkFee,
                "SUCCESS");
    }

    private WalletAsset getOrCreateAssetForLocking(Wallet wallet, Token token) {
        // Lock or create atomically
        return walletAssetRepository.findByWalletAndTokenForUpdate(wallet, token)
                .orElseGet(() -> {
                    WalletAsset newAsset = new WalletAsset(null, wallet, token, BigDecimal.ZERO, LocalDateTime.now());
                    return walletAssetRepository.save(newAsset);
                });
    }

    private String generateCryptoAddress() {
        return "0x" + generateRandomHex(40);
    }

    private String generateRandomHex(int len) {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < len) {
            sb.append(Integer.toHexString(secureRandom.nextInt()));
        }
        return sb.substring(0, len).toLowerCase();
    }

    private void initializeTokenBalances(Wallet wallet) {
        // Ensure standard mock tokens exist in the DB
        Token btc = getOrCreateToken("BTC", "Bitcoin", "bitcoin", 9, new BigDecimal("95000.0000"));
        Token eth = getOrCreateToken("ETH", "Ethereum", "ethereum", 18, new BigDecimal("3200.0000"));
        Token usdt = getOrCreateToken("USDT", "Tether", "tether", 6, BigDecimal.ONE);

        // Airdrop mock welcome assets
        walletAssetRepository.save(new WalletAsset(null, wallet, btc, new BigDecimal("0.05"), LocalDateTime.now()));
        walletAssetRepository.save(new WalletAsset(null, wallet, eth, new BigDecimal("1.25"), LocalDateTime.now()));
        walletAssetRepository.save(new WalletAsset(null, wallet, usdt, new BigDecimal("1000.00"), LocalDateTime.now()));
    }

    private Token getOrCreateToken(String symbol, String name, String tokenId, int decimals, BigDecimal mockUsdPrice) {
        return tokenRepository.findBySymbol(symbol)
                .orElseGet(() -> tokenRepository.save(new Token(null, symbol, name, tokenId, decimals, mockUsdPrice)));
    }
}

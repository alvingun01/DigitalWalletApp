package com.wallet.digitalwallet.repository;

import com.wallet.digitalwallet.model.Token;
import com.wallet.digitalwallet.model.Wallet;
import com.wallet.digitalwallet.model.WalletAsset;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletAssetRepository extends JpaRepository<WalletAsset, UUID> {
    List<WalletAsset> findByWallet(Wallet wallet);
    Optional<WalletAsset> findByWalletAndToken(Wallet wallet, Token token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT wa FROM WalletAsset wa WHERE wa.wallet = :wallet AND wa.token = :token")
    Optional<WalletAsset> findByWalletAndTokenForUpdate(@Param("wallet") Wallet wallet, @Param("token") Token token);
}

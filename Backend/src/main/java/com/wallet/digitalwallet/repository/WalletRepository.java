package com.wallet.digitalwallet.repository;

import com.wallet.digitalwallet.model.User;
import com.wallet.digitalwallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByPublicAddress(String publicAddress);
    Optional<Wallet> findByUser(User user);
}

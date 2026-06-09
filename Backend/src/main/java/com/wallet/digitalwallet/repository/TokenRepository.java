package com.wallet.digitalwallet.repository;

import com.wallet.digitalwallet.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TokenRepository extends JpaRepository<Token, UUID> {
    Optional<Token> findBySymbol(String symbol);
    Optional<Token> findByTokenId(String tokenId);
}

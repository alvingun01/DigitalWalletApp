package com.wallet.digitalwallet.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.wallet.digitalwallet.model.User;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenProvider {

    // A secure HMAC secret key (at least 256 bits)
    private static final String SECRET_KEY = "walletAppSuperSecretCryptoSigningKey2026SecurePass!";
    
    // Expiration duration: 24 hours (in milliseconds)
    private static final long EXPIRATION_TIME_MS = 86_400_000L;

    /**
     * Generates a signed, secure JWT token containing the user claims.
     */
    public String generateToken(User user) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        
        return JWT.create()
                .withSubject(user.getId().toString()) // Set User UUID as subject
                .withClaim("username", user.getUsername())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME_MS))
                .sign(algorithm);
    }

    /**
     * Verifies the token's cryptographic signature and extracts the username.
     * Throws an exception if the token is invalid or expired.
     */
    public String validateTokenAndGetUsername(String token) {
        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        
        JWTVerifier verifier = JWT.require(algorithm)
                .build();
                
        DecodedJWT decodedJWT = verifier.verify(token);
        return decodedJWT.getClaim("username").asString();
    }
}

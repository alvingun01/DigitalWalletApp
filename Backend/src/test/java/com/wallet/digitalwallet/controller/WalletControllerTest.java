package com.wallet.digitalwallet.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wallet.digitalwallet.dto.BuyRequestDTO;
import com.wallet.digitalwallet.dto.SellRequestDTO;
import com.wallet.digitalwallet.model.User;
import com.wallet.digitalwallet.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private com.wallet.digitalwallet.service.WalletService walletService;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        
        User user = new User();
        user.setUsername("testuser");
        user.setHashedPassword(passwordEncoder.encode("securePassword"));
        user = userRepository.save(user);

        walletService.createWallet(user);

        // Authenticate manually with the custom User entity
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    public void testBuyRandomCoin_Success() throws Exception {
        BuyRequestDTO request = new BuyRequestDTO("XYZ", "xyz-coin", new BigDecimal("50.00"));

        mockMvc.perform(post("/api/wallets/buy")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.txHash", notNullValue()))
                .andExpect(jsonPath("$.tokenSymbol", is("XYZ")))
                .andExpect(jsonPath("$.amount").value(new java.math.BigDecimal("50.000000000000000000")));
    }

    @Test
    public void testSellCoin_Success() throws Exception {
        SellRequestDTO request = new SellRequestDTO("BTC", "bitcoin", new BigDecimal("0.01"));

        mockMvc.perform(post("/api/wallets/sell")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.txHash", notNullValue()))
                .andExpect(jsonPath("$.tokenSymbol", is("BTC")))
                .andExpect(jsonPath("$.amount").value(0.01))
                .andExpect(jsonPath("$.usdAmount", notNullValue()));
    }
}

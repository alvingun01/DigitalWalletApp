package com.wallet.digitalwallet.service;

import com.wallet.digitalwallet.dto.RegisterRequest;
import com.wallet.digitalwallet.dto.RegisterResponse;
import com.wallet.digitalwallet.dto.UserResponse;
import com.wallet.digitalwallet.dto.ProfileUpdateRequest;
import com.wallet.digitalwallet.exception.WalletException;
import com.wallet.digitalwallet.model.User;
import com.wallet.digitalwallet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public RegisterResponse registerUser(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new WalletException("Username is already taken");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setHashedPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getCreatedAt()
        );
    }

    @Override
    public UserResponse getProfile(User currentUser) {
        if (currentUser == null) {
            throw new WalletException("User not authenticated");
        }
        return new UserResponse(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getCreatedAt()
        );
    }

    @Override
    @Transactional
    public UserResponse updateProfile(User currentUser, ProfileUpdateRequest updatedData) {
        if (currentUser == null) {
            throw new WalletException("User not authenticated");
        }

        // Check duplicate username if changing
        if (updatedData.getUsername() != null && !currentUser.getUsername().equals(updatedData.getUsername())) {
            userRepository.findByUsername(updatedData.getUsername()).ifPresent(u -> {
                if (!u.getId().equals(currentUser.getId())) {
                    throw new WalletException("Username is already taken");
                }
            });
            currentUser.setUsername(updatedData.getUsername());
        }

        // Optional password update
        if (updatedData.getPassword() != null && !updatedData.getPassword().isEmpty()) {
            currentUser.setHashedPassword(passwordEncoder.encode(updatedData.getPassword()));
        }

        User savedUser = userRepository.save(currentUser);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getCreatedAt()
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}

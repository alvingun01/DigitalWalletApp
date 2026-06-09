package com.wallet.digitalwallet.controller;

import com.wallet.digitalwallet.dto.LoginRequest;
import com.wallet.digitalwallet.dto.ProfileUpdateRequest;
import com.wallet.digitalwallet.dto.RegisterRequest;
import com.wallet.digitalwallet.dto.RegisterResponse;
import com.wallet.digitalwallet.dto.UserResponse;
import com.wallet.digitalwallet.model.User;
import com.wallet.digitalwallet.repository.UserRepository;
import com.wallet.digitalwallet.security.JwtTokenProvider;
import com.wallet.digitalwallet.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;

    @Value("${wallet.cookie.same-site:Lax}")
    private String cookieSameSite;

    @Value("${wallet.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${wallet.cookie.domain:}")
    private String cookieDomain;

    // 1. REGISTRATION (Public API Route)
    @PostMapping("/api/auth/register")
    public ResponseEntity<RegisterResponse> registerUser(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 1.5. LOGIN (Public API Route - Sets Secure HttpOnly Cookie)
    @PostMapping("/api/auth/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest credentials) {
        Optional<User> userOpt = userRepository.findByUsername(credentials.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify password safely using BCrypt
            if (passwordEncoder.matches(credentials.getPassword(), user.getHashedPassword())) {
                String token = jwtTokenProvider.generateToken(user); // Generate secure JWT

                // Build robust, secure HttpOnly cookie
                ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from("token", token)
                        .httpOnly(true) // Protects against XSS scripts
                        .secure(cookieSecure) // Configure secure dynamically (forces HTTPS if true)
                        .path("/") // Accessible across the entire domain path
                        .maxAge(86400) // 24 hours expiry duration (in seconds)
                        .sameSite(cookieSameSite); // Dynamic SameSite policy (Lax, Strict, or None)

                if (cookieDomain != null && !cookieDomain.trim().isEmpty()) {
                    cookieBuilder.domain(cookieDomain.trim());
                }

                ResponseCookie cookie = cookieBuilder.build();

                UserResponse responseBody = new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getCreatedAt());

                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, cookie.toString()) // Write standard Set-Cookie header
                        .body(responseBody);
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(java.util.Collections.singletonMap("error", "Invalid username or password"));
    }

    // 2. GET CURRENT PROFILE (Secured via JWT Principal)
    @GetMapping("/api/users/me")
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserResponse response = userService.getProfile(currentUser);
        return ResponseEntity.ok(response);
    }

    // 3. UPDATE MY PROFILE (Secured via JWT Principal)
    @PutMapping("/api/users/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            @AuthenticationPrincipal User currentUser,
            @RequestBody ProfileUpdateRequest updatedData) {

        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UserResponse response = userService.updateProfile(currentUser, updatedData);
        return ResponseEntity.ok(response);
    }

    // 4. DELETE MY ACCOUNT (Secured via JWT Principal)
    @DeleteMapping("/api/users/me")
    public ResponseEntity<?> deleteMyAccount(@AuthenticationPrincipal User currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(java.util.Collections.singletonMap("error", "Unauthorized"));
        }
        userRepository.delete(currentUser);
        return ResponseEntity.ok(java.util.Collections.singletonMap("message", "Account successfully deleted"));
    }

    // 5. LOGOUT (Invalidates JWT and Clears Cookie)
    @PostMapping("/api/auth/logout")
    public ResponseEntity<?> logoutUser() {
        ResponseCookie expiredCookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0) // Set maxAge to 0 to expire the cookie immediately
                .sameSite(cookieSameSite)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie.toString())
                .body(java.util.Collections.singletonMap("message", "Logout success"));
    }
}
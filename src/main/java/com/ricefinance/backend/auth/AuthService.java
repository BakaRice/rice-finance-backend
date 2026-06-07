package com.ricefinance.backend.auth;

import com.ricefinance.backend.auth.AuthDtos.AuthResponse;
import com.ricefinance.backend.auth.AuthDtos.LoginRequest;
import com.ricefinance.backend.auth.AuthDtos.RefreshRequest;
import com.ricefinance.backend.auth.AuthDtos.RegisterRequest;
import com.ricefinance.backend.common.ApiException;
import com.ricefinance.backend.user.User;
import com.ricefinance.backend.user.UserDto;
import com.ricefinance.backend.user.UserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        String baseCurrency = request.baseCurrency() == null || request.baseCurrency().isBlank()
                ? "CNY"
                : request.baseCurrency().trim().toUpperCase();
        User user = userRepository.save(new User(
                email,
                passwordEncoder.encode(request.password()),
                request.displayName(),
                baseCurrency));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(TokenHash.sha256(request.refreshToken()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (!refreshToken.isActive()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
        refreshToken.revoke();
        return issueTokens(refreshToken.getUser());
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.findByTokenHash(TokenHash.sha256(refreshTokenValue)).ifPresent(RefreshToken::revoke);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.createAccessToken(user.getId(), user.getEmail());
        String refreshTokenValue = newRefreshTokenValue();
        refreshTokenRepository.save(new RefreshToken(
                user,
                TokenHash.sha256(refreshTokenValue),
                Instant.now().plusSeconds(jwtProperties.refreshTokenDays() * 24 * 60 * 60)));
        return new AuthResponse(accessToken, refreshTokenValue, UserDto.from(user));
    }

    private String newRefreshTokenValue() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

package com.delulufoods.auth.service;

import com.delulufoods.auth.dto.request.*;
import com.delulufoods.auth.dto.response.AuthResponse;
import com.delulufoods.auth.entity.AuthAccount;
import com.delulufoods.auth.entity.RefreshToken;
import com.delulufoods.auth.exception.AuthException;
import com.delulufoods.auth.repository.AuthAccountRepository;
import com.delulufoods.auth.repository.RefreshTokenRepository;
import com.delulufoods.auth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Core authentication service.
 * Handles signup, login, token refresh, password changes, and account management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final AuthAccountRepository authAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${delulu.jwt.refresh-token-expiry}")
    private long refreshTokenExpiry;

    // ─────────────────────────────────────────────────────────────────────────
    // SIGNUP
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Registers a new account.
     * Validates uniqueness, hashes the password, and creates the account.
     */
    public AuthResponse signup(SignupRequest request) {
        // Check if email already exists
        if (authAccountRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new AuthException(
                "An account with this email already exists.",
                HttpStatus.CONFLICT
            );
        }

        AuthAccount account = AuthAccount.builder()
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .isActive(true)
                .isEmailVerified(false)
                .build();

        account = authAccountRepository.save(account);
        log.info("New account registered: email={}, role={}", account.getEmail(), account.getRole());

        // Issue tokens immediately on signup (no email verification required for now)
        return buildAuthResponse(account);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Authenticates a user and returns JWT tokens.
     */
    public AuthResponse login(LoginRequest request) {
        AuthAccount account = authAccountRepository
                .findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new AuthException(
                    "Invalid email or password.",
                    HttpStatus.UNAUTHORIZED
                ));

        if (!account.getIsActive()) {
            throw new AuthException(
                "Your account has been deactivated. Please contact support.",
                HttpStatus.FORBIDDEN
            );
        }

        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new AuthException(
                "Invalid email or password.",
                HttpStatus.UNAUTHORIZED
            );
        }

        log.info("User logged in: email={}", account.getEmail());
        return buildAuthResponse(account);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TOKEN REFRESH
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Exchanges a valid refresh token for a new access token + rotated refresh token.
     */
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository
                .findByToken(request.getRefreshToken())
                .orElseThrow(() -> new AuthException(
                    "Invalid refresh token.",
                    HttpStatus.UNAUTHORIZED
                ));

        if (!storedToken.isValid()) {
            throw new AuthException(
                "Refresh token has expired or been revoked. Please log in again.",
                HttpStatus.UNAUTHORIZED
            );
        }

        AuthAccount account = storedToken.getAccount();

        // Rotate refresh token (security best practice)
        refreshTokenRepository.delete(storedToken);

        log.info("Token refreshed for userId={}", account.getId());
        return buildAuthResponse(account);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Revokes the user's refresh token, effectively logging them out.
     */
    public void logout(Long accountId) {
        AuthAccount account = authAccountRepository.findById(accountId)
                .orElseThrow(() -> new AuthException("Account not found.", HttpStatus.NOT_FOUND));

        refreshTokenRepository.deleteByAccount(account);
        log.info("User logged out: accountId={}", accountId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CHANGE PASSWORD
    // ─────────────────────────────────────────────────────────────────────────

    public void changePassword(Long accountId, ChangePasswordRequest request) {
        AuthAccount account = authAccountRepository.findById(accountId)
                .orElseThrow(() -> new AuthException("Account not found.", HttpStatus.NOT_FOUND));

        if (!passwordEncoder.matches(request.getCurrentPassword(), account.getPasswordHash())) {
            throw new AuthException("Current password is incorrect.", HttpStatus.BAD_REQUEST);
        }

        account.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        authAccountRepository.save(account);

        // Invalidate all sessions when password is changed (security)
        refreshTokenRepository.revokeAllTokensForAccount(account);
        log.info("Password changed for accountId={}", accountId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FORGOT / RESET PASSWORD
    // ─────────────────────────────────────────────────────────────────────────

    public String initiatePasswordReset(String email) {
        AuthAccount account = authAccountRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new AuthException(
                    "No account found with this email.",
                    HttpStatus.NOT_FOUND
                ));

        String resetToken = UUID.randomUUID().toString();
        account.setPasswordResetToken(resetToken);
        account.setPasswordResetTokenExpiresAt(LocalDateTime.now().plusHours(1));
        authAccountRepository.save(account);

        // In production: send this token via email (notification-service handles that)
        log.info("Password reset initiated for email={}", email);
        return resetToken;
    }

    public void resetPassword(String resetToken, String newPassword) {
        AuthAccount account = authAccountRepository.findByPasswordResetToken(resetToken)
                .orElseThrow(() -> new AuthException(
                    "Invalid or expired password reset token.",
                    HttpStatus.BAD_REQUEST
                ));

        if (account.getPasswordResetTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AuthException(
                "Password reset token has expired. Please request a new one.",
                HttpStatus.BAD_REQUEST
            );
        }

        account.setPasswordHash(passwordEncoder.encode(newPassword));
        account.setPasswordResetToken(null);
        account.setPasswordResetTokenExpiresAt(null);
        authAccountRepository.save(account);

        refreshTokenRepository.revokeAllTokensForAccount(account);
        log.info("Password reset completed for accountId={}", account.getId());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Generates access + refresh tokens for an account and returns the auth response.
     * If a refresh token already exists, it is replaced (single active session per user).
     */
    private AuthResponse buildAuthResponse(AuthAccount account) {
        String accessToken = jwtTokenProvider.generateAccessToken(account);
        String refreshTokenValue = jwtTokenProvider.generateRefreshToken(account);

        // Replace existing refresh token
        refreshTokenRepository.findByAccount(account)
                .ifPresent(refreshTokenRepository::delete);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenValue)
                .account(account)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiry / 1000))
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpirySeconds())
                .accountId(account.getId())
                .email(account.getEmail())
                .role(account.getRole())
                .build();
    }
}

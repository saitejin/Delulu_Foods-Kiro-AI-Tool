package com.delulufoods.auth.controller;

import com.delulufoods.auth.dto.request.*;
import com.delulufoods.auth.dto.response.ApiResponse;
import com.delulufoods.auth.dto.response.AuthResponse;
import com.delulufoods.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for all authentication operations.
 *
 * Base URL: /api/v1/auth
 *
 * Public endpoints (no token required):
 *   POST /signup              - Register a new account
 *   POST /login               - Login and get tokens
 *   POST /refresh-token       - Get a new access token using refresh token
 *   POST /forgot-password     - Initiate password reset flow
 *   POST /reset-password      - Complete password reset with token
 *
 * Protected endpoints (token required):
 *   POST /logout              - Invalidate current session
 *   PUT  /change-password     - Change password while logged in
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ─── POST /api/v1/auth/signup ─────────────────────────────────────────
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthResponse>> signup(
            @Valid @RequestBody SignupRequest request) {

        AuthResponse response = authService.signup(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully. Welcome to Delulu Foods!", response));
    }

    // ─── POST /api/v1/auth/login ──────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful. Let's get delulu!", response));
    }

    // ─── POST /api/v1/auth/refresh-token ──────────────────────────────────
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully.", response));
    }

    // ─── POST /api/v1/auth/logout ─────────────────────────────────────────
    // accountId is extracted from the gateway-injected header
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestHeader("X-Delulu-User-Id") Long accountId) {

        authService.logout(accountId);
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully. See you soon!"));
    }

    // ─── PUT /api/v1/auth/change-password ─────────────────────────────────
    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @Valid @RequestBody ChangePasswordRequest request) {

        authService.changePassword(accountId, request);
        return ResponseEntity.ok(ApiResponse.success("Password updated successfully."));
    }

    // ─── POST /api/v1/auth/forgot-password ────────────────────────────────
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @RequestParam String email) {

        // We return success regardless of whether email exists (prevents enumeration attacks)
        try {
            authService.initiatePasswordReset(email);
        } catch (Exception ignored) {
            // Intentionally swallowed - don't reveal if email exists
        }
        return ResponseEntity.ok(ApiResponse.success(
            "If an account with this email exists, a reset link has been sent."));
    }

    // ─── POST /api/v1/auth/reset-password ─────────────────────────────────
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {

        authService.resetPassword(token, newPassword);
        return ResponseEntity.ok(ApiResponse.success("Password has been reset successfully. Please log in."));
    }
}

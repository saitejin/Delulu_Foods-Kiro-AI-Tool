package com.delulufoods.user.controller;

import com.delulufoods.user.dto.request.AddressRequest;
import com.delulufoods.user.dto.request.CreateProfileRequest;
import com.delulufoods.user.dto.response.AddressResponse;
import com.delulufoods.user.dto.response.ApiResponse;
import com.delulufoods.user.dto.response.UserProfileResponse;
import com.delulufoods.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for user profile and address management.
 *
 * Base URL: /api/v1/users
 *
 * All endpoints are protected (require valid JWT via API Gateway).
 * User identity comes from headers injected by the gateway.
 *
 * Endpoints:
 *   POST   /profile          - Create user profile
 *   GET    /profile          - Get own profile
 *   PUT    /profile          - Update profile
 *   POST   /addresses        - Add a delivery address
 *   GET    /addresses        - Get all saved addresses
 *   PUT    /addresses/{id}   - Update an address
 *   DELETE /addresses/{id}   - Delete an address
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ─── Profile Endpoints ────────────────────────────────────────────────────

    @PostMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> createProfile(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @RequestHeader("X-Delulu-User-Email") String email,
            @Valid @RequestBody CreateProfileRequest request) {

        UserProfileResponse profile = userService.createProfile(accountId, email, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Profile created successfully!", profile));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            @RequestHeader("X-Delulu-User-Id") Long accountId) {

        UserProfileResponse profile = userService.getProfile(accountId);
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully.", profile));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @Valid @RequestBody CreateProfileRequest request) {

        UserProfileResponse profile = userService.updateProfile(accountId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully.", profile));
    }

    // ─── Address Endpoints ────────────────────────────────────────────────────

    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @Valid @RequestBody AddressRequest request) {

        AddressResponse address = userService.addAddress(accountId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address added successfully.", address));
    }

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(
            @RequestHeader("X-Delulu-User-Id") Long accountId) {

        List<AddressResponse> addresses = userService.getAddresses(accountId);
        return ResponseEntity.ok(ApiResponse.success("Addresses fetched.", addresses));
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {

        AddressResponse address = userService.updateAddress(accountId, addressId, request);
        return ResponseEntity.ok(ApiResponse.success("Address updated successfully.", address));
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @RequestHeader("X-Delulu-User-Id") Long accountId,
            @PathVariable Long addressId) {

        userService.deleteAddress(accountId, addressId);
        return ResponseEntity.ok(ApiResponse.success("Address removed successfully."));
    }
}

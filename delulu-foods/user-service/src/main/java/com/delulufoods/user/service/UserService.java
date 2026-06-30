package com.delulufoods.user.service;

import com.delulufoods.user.dto.request.AddressRequest;
import com.delulufoods.user.dto.request.CreateProfileRequest;
import com.delulufoods.user.dto.response.AddressResponse;
import com.delulufoods.user.dto.response.UserProfileResponse;
import com.delulufoods.user.entity.DeliveryAddress;
import com.delulufoods.user.entity.UserProfile;
import com.delulufoods.user.exception.UserException;
import com.delulufoods.user.repository.DeliveryAddressRepository;
import com.delulufoods.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserProfileRepository userProfileRepository;
    private final DeliveryAddressRepository deliveryAddressRepository;

    // ─── Create Profile ──────────────────────────────────────────────────────

    public UserProfileResponse createProfile(Long accountId, String email, CreateProfileRequest request) {
        if (userProfileRepository.findByAccountId(accountId).isPresent()) {
            throw new UserException("Profile already exists for this account.", HttpStatus.CONFLICT);
        }

        if (request.getPhone() != null && userProfileRepository.existsByPhone(request.getPhone())) {
            throw new UserException("This phone number is already linked to another account.", HttpStatus.CONFLICT);
        }

        UserProfile profile = UserProfile.builder()
                .accountId(accountId)
                .email(email)
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .phone(request.getPhone())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender() != null ? request.getGender() : UserProfile.Gender.PREFER_NOT_TO_SAY)
                .walletBalance(0.0)
                .loyaltyPoints(0)
                .isActive(true)
                .build();

        profile = userProfileRepository.save(profile);
        log.info("Profile created for accountId={}", accountId);
        return mapToResponse(profile);
    }

    // ─── Get Profile ─────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long accountId) {
        UserProfile profile = findProfileByAccountId(accountId);
        return mapToResponse(profile);
    }

    // ─── Update Profile ──────────────────────────────────────────────────────

    public UserProfileResponse updateProfile(Long accountId, CreateProfileRequest request) {
        UserProfile profile = findProfileByAccountId(accountId);

        if (request.getPhone() != null && !request.getPhone().equals(profile.getPhone())) {
            if (userProfileRepository.existsByPhone(request.getPhone())) {
                throw new UserException("This phone number is already in use.", HttpStatus.CONFLICT);
            }
            profile.setPhone(request.getPhone());
        }

        if (request.getFirstName() != null) profile.setFirstName(request.getFirstName().trim());
        if (request.getLastName() != null) profile.setLastName(request.getLastName().trim());
        if (request.getDateOfBirth() != null) profile.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) profile.setGender(request.getGender());

        return mapToResponse(userProfileRepository.save(profile));
    }

    // ─── Addresses ───────────────────────────────────────────────────────────

    public AddressResponse addAddress(Long accountId, AddressRequest request) {
        UserProfile profile = findProfileByAccountId(accountId);

        if (deliveryAddressRepository.countByUserProfile(profile) >= 5) {
            throw new UserException("You can save a maximum of 5 addresses.", HttpStatus.BAD_REQUEST);
        }

        // If new address is default, clear others
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            deliveryAddressRepository.clearDefaultForUser(profile);
        }

        DeliveryAddress address = DeliveryAddress.builder()
                .userProfile(profile)
                .addressLabel(request.getAddressLabel())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .landmark(request.getLandmark())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .build();

        return mapAddressToResponse(deliveryAddressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long accountId) {
        UserProfile profile = findProfileByAccountId(accountId);
        return deliveryAddressRepository.findByUserProfile(profile)
                .stream().map(this::mapAddressToResponse).collect(Collectors.toList());
    }

    public AddressResponse updateAddress(Long accountId, Long addressId, AddressRequest request) {
        UserProfile profile = findProfileByAccountId(accountId);
        DeliveryAddress address = deliveryAddressRepository.findById(addressId)
                .orElseThrow(() -> new UserException("Address not found.", HttpStatus.NOT_FOUND));

        if (!address.getUserProfile().getId().equals(profile.getId())) {
            throw new UserException("You don't have permission to update this address.", HttpStatus.FORBIDDEN);
        }

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            deliveryAddressRepository.clearDefaultForUser(profile);
        }

        address.setAddressLabel(request.getAddressLabel());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setLandmark(request.getLandmark());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        if (request.getIsDefault() != null) address.setIsDefault(request.getIsDefault());

        return mapAddressToResponse(deliveryAddressRepository.save(address));
    }

    public void deleteAddress(Long accountId, Long addressId) {
        UserProfile profile = findProfileByAccountId(accountId);
        DeliveryAddress address = deliveryAddressRepository.findById(addressId)
                .orElseThrow(() -> new UserException("Address not found.", HttpStatus.NOT_FOUND));

        if (!address.getUserProfile().getId().equals(profile.getId())) {
            throw new UserException("You don't have permission to delete this address.", HttpStatus.FORBIDDEN);
        }
        deliveryAddressRepository.delete(address);
    }

    // ─── Wallet & Loyalty ────────────────────────────────────────────────────

    public void addLoyaltyPoints(Long accountId, Integer points) {
        UserProfile profile = findProfileByAccountId(accountId);
        profile.setLoyaltyPoints(profile.getLoyaltyPoints() + points);
        userProfileRepository.save(profile);
    }

    public void deductWalletBalance(Long accountId, Double amount) {
        UserProfile profile = findProfileByAccountId(accountId);
        if (profile.getWalletBalance() < amount) {
            throw new UserException("Insufficient wallet balance.", HttpStatus.BAD_REQUEST);
        }
        profile.setWalletBalance(profile.getWalletBalance() - amount);
        userProfileRepository.save(profile);
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────

    private UserProfile findProfileByAccountId(Long accountId) {
        return userProfileRepository.findByAccountId(accountId)
                .orElseThrow(() -> new UserException(
                    "User profile not found. Please complete your profile setup.",
                    HttpStatus.NOT_FOUND
                ));
    }

    private UserProfileResponse mapToResponse(UserProfile profile) {
        return UserProfileResponse.builder()
                .id(profile.getId())
                .accountId(profile.getAccountId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .fullName(profile.getFullName())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .dateOfBirth(profile.getDateOfBirth())
                .gender(profile.getGender())
                .profilePictureUrl(profile.getProfilePictureUrl())
                .walletBalance(profile.getWalletBalance())
                .loyaltyPoints(profile.getLoyaltyPoints())
                .savedAddresses(profile.getSavedAddresses().stream()
                        .map(this::mapAddressToResponse).collect(Collectors.toList()))
                .createdAt(profile.getCreatedAt())
                .build();
    }

    private AddressResponse mapAddressToResponse(DeliveryAddress address) {
        return AddressResponse.builder()
                .id(address.getId())
                .addressLabel(address.getAddressLabel())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .pincode(address.getPincode())
                .landmark(address.getLandmark())
                .latitude(address.getLatitude())
                .longitude(address.getLongitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}

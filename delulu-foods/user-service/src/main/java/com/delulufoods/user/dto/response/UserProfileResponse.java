package com.delulufoods.user.dto.response;

import com.delulufoods.user.entity.UserProfile;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class UserProfileResponse {

    private Long id;
    private Long accountId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private UserProfile.Gender gender;
    private String profilePictureUrl;
    private Double walletBalance;
    private Integer loyaltyPoints;
    private List<AddressResponse> savedAddresses;
    private LocalDateTime createdAt;
}

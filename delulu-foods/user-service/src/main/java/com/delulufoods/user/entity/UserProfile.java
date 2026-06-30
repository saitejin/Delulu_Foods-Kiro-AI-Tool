package com.delulufoods.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores user profile information.
 * The accountId links to the corresponding record in auth-service.
 * Keeping auth and profile separate follows the Single Responsibility Principle.
 */
@Entity
@Table(name = "user_profiles",
    indexes = {
        @Index(name = "idx_account_id", columnList = "accountId", unique = true),
        @Index(name = "idx_phone", columnList = "phone")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to auth-service's AuthAccount.id
    @Column(nullable = false, unique = true)
    private Long accountId;

    @Column(nullable = false, length = 60)
    private String firstName;

    @Column(nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 15)
    private String phone;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    @Builder.Default
    private Gender gender = Gender.PREFER_NOT_TO_SAY;

    @Column(length = 512)
    private String profilePictureUrl;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Wallet/credits for promotional discounts
    @Column(nullable = false)
    @Builder.Default
    private Double walletBalance = 0.0;

    // Cumulative loyalty points
    @Column(nullable = false)
    @Builder.Default
    private Integer loyaltyPoints = 0;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DeliveryAddress> savedAddresses = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public enum Gender {
        MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
    }
}

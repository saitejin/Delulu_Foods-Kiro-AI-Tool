package com.delulufoods.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Represents authentication credentials for any user of the Delulu Foods platform.
 * This entity lives in the auth-service database. Profile info lives in user-service.
 *
 * Roles:
 *  - CUSTOMER    : Regular users who order food
 *  - CHEF        : Restaurant owner / manager
 *  - RIDER       : Delivery agent
 *  - ADMIN       : Platform administrator
 */
@Entity
@Table(
    name = "auth_accounts",
    indexes = {
        @Index(name = "idx_email", columnList = "email", unique = true)
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountRole role;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isEmailVerified = false;

    @Column(length = 10)
    private String emailOtp;

    private LocalDateTime otpExpiresAt;

    private String passwordResetToken;

    private LocalDateTime passwordResetTokenExpiresAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum AccountRole {
        CUSTOMER, CHEF, RIDER, ADMIN
    }
}

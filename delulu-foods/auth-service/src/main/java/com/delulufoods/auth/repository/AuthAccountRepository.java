package com.delulufoods.auth.repository;

import com.delulufoods.auth.entity.AuthAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthAccountRepository extends JpaRepository<AuthAccount, Long> {

    Optional<AuthAccount> findByEmail(String email);

    boolean existsByEmail(String email);

    @Modifying
    @Query("UPDATE AuthAccount a SET a.isEmailVerified = true, a.emailOtp = null, a.otpExpiresAt = null WHERE a.email = :email")
    void markEmailAsVerified(String email);

    Optional<AuthAccount> findByPasswordResetToken(String token);
}

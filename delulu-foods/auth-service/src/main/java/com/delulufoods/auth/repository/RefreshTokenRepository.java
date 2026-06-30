package com.delulufoods.auth.repository;

import com.delulufoods.auth.entity.AuthAccount;
import com.delulufoods.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByAccount(AuthAccount account);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.isRevoked = true WHERE r.account = :account")
    void revokeAllTokensForAccount(AuthAccount account);

    void deleteByAccount(AuthAccount account);
}

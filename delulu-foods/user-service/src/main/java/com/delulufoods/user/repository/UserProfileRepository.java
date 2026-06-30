package com.delulufoods.user.repository;

import com.delulufoods.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByAccountId(Long accountId);

    Optional<UserProfile> findByEmail(String email);

    Optional<UserProfile> findByPhone(String phone);

    boolean existsByPhone(String phone);
}

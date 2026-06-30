package com.delulufoods.user.repository;

import com.delulufoods.user.entity.DeliveryAddress;
import com.delulufoods.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryAddressRepository extends JpaRepository<DeliveryAddress, Long> {

    List<DeliveryAddress> findByUserProfile(UserProfile userProfile);

    Optional<DeliveryAddress> findByUserProfileAndIsDefault(UserProfile userProfile, boolean isDefault);

    @Modifying
    @Query("UPDATE DeliveryAddress d SET d.isDefault = false WHERE d.userProfile = :userProfile")
    void clearDefaultForUser(UserProfile userProfile);

    int countByUserProfile(UserProfile userProfile);
}

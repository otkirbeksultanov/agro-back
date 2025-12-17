package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerNotificationSettings;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FarmerNotificationSettingsRepository extends JpaRepository<FarmerNotificationSettings, Long> {
    Optional<FarmerNotificationSettings> findByFarmer(FarmerProfile farmer);
}

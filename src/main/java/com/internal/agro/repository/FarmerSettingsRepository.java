package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.farmer.FarmerSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FarmerSettingsRepository extends JpaRepository<FarmerSettings, Long> {
    Optional<FarmerSettings> findByFarmer(FarmerProfile farmer);
}

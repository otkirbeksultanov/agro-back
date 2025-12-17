package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerFinanceSettings;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FarmerFinanceSettingsRepository extends JpaRepository<FarmerFinanceSettings, Long> {
    Optional<FarmerFinanceSettings> findByFarmer(FarmerProfile farmer);
}

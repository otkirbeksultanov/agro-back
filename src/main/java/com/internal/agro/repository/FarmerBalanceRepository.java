package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerBalance;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FarmerBalanceRepository extends JpaRepository<FarmerBalance, Long> {
    Optional<FarmerBalance> findByFarmer(FarmerProfile farmerProfile);
}

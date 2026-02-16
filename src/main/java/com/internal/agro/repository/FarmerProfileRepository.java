package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {

    Optional<FarmerProfile> findByUserId(String userId);

    boolean existsByFarmName(String farmName);

    boolean existsByIinBin(String iinBin);

    FarmerProfile getByUserId(String userId);

    java.util.List<FarmerProfile> findByVerificationStatusOrderByFarmNameAsc(FarmerProfile.VerificationStatus status);
}


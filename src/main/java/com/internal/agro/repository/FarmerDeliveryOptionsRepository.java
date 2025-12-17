package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerDeliveryOptions;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FarmerDeliveryOptionsRepository extends JpaRepository<FarmerDeliveryOptions, Long> {
    Optional<FarmerDeliveryOptions> findByFarmer(FarmerProfile farmer);
}

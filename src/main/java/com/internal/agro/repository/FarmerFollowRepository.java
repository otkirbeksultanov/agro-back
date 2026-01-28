package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerFollow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FarmerFollowRepository extends JpaRepository<FarmerFollow, Long> {
    boolean existsByCustomerUserIdAndFarmerId(String userId, Long farmerId);

    Optional<FarmerFollow> findByCustomerUserIdAndFarmerId(String userId, Long farmerId);

    long countByFarmerId(Long farmerId);
}

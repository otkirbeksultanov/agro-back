package com.internal.agro.repository;

import com.internal.agro.entity.customer.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    Optional<CustomerProfile> findByUserId(String userId);
    boolean existsByUserId(String userId);
}

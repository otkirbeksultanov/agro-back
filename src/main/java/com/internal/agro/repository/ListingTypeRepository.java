package com.internal.agro.repository;

import com.internal.agro.entity.product.ListingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ListingTypeRepository extends JpaRepository<ListingType, Long> {
    Optional<ListingType> findByCode(String code);
}

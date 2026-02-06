package com.internal.agro.repository;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRatingRepository extends JpaRepository<ProductRating, Long> {
    List<ProductRating> findByProductId(Long productId);

    Optional<ProductRating> findByProductIdAndCustomerId(Long productId, Long customerId);

    boolean existsByProductIdAndCustomerId(Long productId, Long customerId);

    Page<ProductRating> findByProduct_Id(Long productId, Pageable pageable);

    Page<ProductRating> getProductRatingByCustomer(CustomerProfile customer, Pageable pageable);

    Integer countByProduct(Product product);

    long countByProduct_Farmer_Id(Long farmerId);

    @Query("SELECT AVG(r.rating) FROM ProductRating r WHERE r.product.farmer.id = :farmerId")
    Double getAverageRatingByFarmerId(Long farmerId);
    
    // Farmer reviews methods
    Page<ProductRating> findByProduct_Farmer(FarmerProfile farmer, Pageable pageable);
    
    @Query("SELECT r FROM ProductRating r WHERE r.product.farmer = :farmer AND r.farmerReply IS NULL")
    Page<ProductRating> findUnansweredByFarmer(@Param("farmer") FarmerProfile farmer, Pageable pageable);
    
    @Query("SELECT r FROM ProductRating r WHERE r.product.farmer = :farmer AND r.farmerReply IS NOT NULL")
    Page<ProductRating> findAnsweredByFarmer(@Param("farmer") FarmerProfile farmer, Pageable pageable);
    
    @Query("SELECT COUNT(r) FROM ProductRating r WHERE r.product.farmer = :farmer AND r.farmerReply IS NULL")
    Long countUnansweredByFarmer(@Param("farmer") FarmerProfile farmer);
    
    @Query("SELECT r FROM ProductRating r WHERE r.product.farmer = :farmer AND r.rating = :rating")
    Page<ProductRating> findByFarmerAndRating(@Param("farmer") FarmerProfile farmer, @Param("rating") Integer rating, Pageable pageable);
}


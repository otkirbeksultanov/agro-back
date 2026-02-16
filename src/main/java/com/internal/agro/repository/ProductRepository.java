package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    boolean existsBySlug(String slug);

    Page<Product> findAllByStatusAndStockQuantityGreaterThan(
            ProductStatus status,
            Integer stockQuantity,
            Pageable pageable);

    Product getProductBySlug(String slug);

    @Query("""
        SELECT p FROM Product p
        WHERE p.id IN (
            SELECT DISTINCT p2.id FROM Product p2
            LEFT JOIN p2.categories c
            LEFT JOIN p2.productType pt
            WHERE (LOWER(p2.title) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p2.description) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(pt.name) LIKE LOWER(CONCAT('%', :query, '%')))
               AND p2.status = 'PUBLISHED'
               AND p2.isActive = true
        )
    """)
    List<Product> searchByName(@Param("query") String query, Pageable pageable);

    @Query("""
        SELECT p FROM Product p
        WHERE p.id IN (
            SELECT DISTINCT p2.id FROM Product p2
            LEFT JOIN p2.categories c
            LEFT JOIN p2.productType pt
            WHERE p2.farmer = :farmer
              AND (LOWER(p2.title) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p2.description) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(pt.name) LIKE LOWER(CONCAT('%', :query, '%')))
        )
    """)
    List<Product> searchByName(@Param("query") String query, FarmerProfile farmer);

    Product getProductById(Long id);

    Page<Product> findAllByFarmer(FarmerProfile farmer, Pageable pageable);

    @Query("""
                SELECT pc.id
                FROM Product p
                JOIN p.categories pc
                WHERE p.status = 'PUBLISHED'
                  AND p.isActive = true
                GROUP BY pc.id
                ORDER BY COUNT(p.id) DESC
            """)
    List<Long> findTopCategoryIds(Pageable pageable);

    @Query("""
                SELECT p
                FROM Product p
                JOIN p.categories c
                WHERE c.id = :categoryId
                AND p.status = 'PUBLISHED'
                AND p.isActive = true
                ORDER BY p.createdAt DESC
            """)
    List<Product> findTopProductsByCategory(@Param("categoryId") Long categoryId, Pageable pageable);

    long countByFarmerId(Long farmerId);
}

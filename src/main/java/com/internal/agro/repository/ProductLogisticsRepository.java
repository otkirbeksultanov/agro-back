package com.internal.agro.repository;

import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductLogistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductLogisticsRepository extends JpaRepository<ProductLogistics, Long> {
    ProductLogistics findByProduct(Product product);
}

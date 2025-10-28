package com.internal.agro.repository;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Favorite;
import com.internal.agro.entity.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    boolean existsByCustomerAndProduct(CustomerProfile customer, Product product);

    void deleteByCustomerAndProduct(CustomerProfile customer, Product product);

    List<Favorite> findByCustomer(CustomerProfile customer);

    long countByProduct(Product product);

    long countByCustomer(CustomerProfile customer);
}

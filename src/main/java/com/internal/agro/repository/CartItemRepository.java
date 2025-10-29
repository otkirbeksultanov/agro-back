package com.internal.agro.repository;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
    void deleteAllByCart(Cart cart);

    @Query("""
    SELECT COUNT(ci) > 0
    FROM CartItem ci
    WHERE ci.cart.customer = :customer
      AND ci.cart.status = 'ACTIVE'
      AND ci.product.id = :productId
""")
    boolean existsByCustomerAndProductId(@Param("customer") CustomerProfile customer,
                                         @Param("productId") Long productId);

    int countByCart_CustomerAndCart_Status(CustomerProfile customer, CartStatus status);
}

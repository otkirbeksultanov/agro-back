package com.internal.agro.repository;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartStatus;
import com.internal.agro.entity.customer.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerAndStatus(CustomerProfile customer, CartStatus status);

    Optional<Cart> findByCustomer(CustomerProfile customer);
}

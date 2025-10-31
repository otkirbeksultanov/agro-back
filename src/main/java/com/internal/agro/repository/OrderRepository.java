package com.internal.agro.repository;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByCustomerId(Long customerId);
    Long countByCustomer(CustomerProfile customer);
    Long countByCustomerAndStatus(CustomerProfile customer, OrderStatus status);
    Long countByCustomerAndStatusIn(CustomerProfile customer, List<OrderStatus> statuses);

    List<Order> findAllByFarmer(FarmerProfile farmer);
}

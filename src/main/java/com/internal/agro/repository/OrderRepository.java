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

    @Query("select case when count(o) > 0 then true else false end " +
            "from Order o " +
            "join o.subOrders s " +
            "join s.items i " +
            "where o.customer.id = :customerId " +
            "and i.product.id = :productId " +
            "and s.status in (com.internal.agro.entity.order.OrderStatus.DELIVERED, com.internal.agro.entity.order.OrderStatus.COMPLETED)")
    boolean existsByCustomerIdAndItemsProductId(@Param("customerId") Long customerId,
                                                @Param("productId") Long productId);

}

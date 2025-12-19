package com.internal.agro.repository;

import com.internal.agro.entity.order.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query(value = """
            SELECT\s
                           TO_CHAR(so.created_at, 'YYYY-MM-DD') AS day,
                           SUM(oi.subtotal) AS total
                       FROM order_items oi
                       JOIN sub_orders so ON oi.sub_order_id = so.id
                       WHERE so.farmer_id = :farmerId
                         AND so.created_at BETWEEN :startDate AND :endDate
                       GROUP BY day
                       ORDER BY day;
        """, nativeQuery = true)
    List<Object[]> getSalesByPeriod(
            @Param("farmerId") Long farmerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("dateFormat") String dateFormat
    );
}

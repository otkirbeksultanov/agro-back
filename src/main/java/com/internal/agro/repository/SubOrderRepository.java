package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.SubOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SubOrderRepository extends JpaRepository<SubOrder, Long> {
        List<SubOrder> findAllByFarmer(FarmerProfile farmer);

        List<SubOrder> findAllByOrder(com.internal.agro.entity.order.Order order);

        List<SubOrder> findByFarmerIdAndCreatedAtBetween(
                        Long farmerId,
                        LocalDateTime start,
                        LocalDateTime end);

        @Query("SELECT so FROM SubOrder so WHERE so.farmer.id = :farmerId " +
                        "AND so.createdAt BETWEEN :start AND :end " +
                        "ORDER BY so.createdAt")
        List<SubOrder> findSalesData(
                        @Param("farmerId") Long farmerId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT COUNT(DISTINCT o.customer.id) FROM SubOrder so " +
                        "JOIN so.order o " +
                        "WHERE so.farmer.id = :farmerId")
        Long countTotalUniqueCustomers(@Param("farmerId") Long farmerId);

        @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM SubOrder so " +
                        "JOIN so.items oi " +
                        "WHERE so.farmer.id = :farmerId")
        Long sumTotalOrderedItems(@Param("farmerId") Long farmerId);

        @Query("SELECT COALESCE(SUM(so.totalAmount), 0) FROM SubOrder so " +
                        "WHERE so.farmer.id = :farmerId")
        Double getTotalSalesAmount(@Param("farmerId") Long farmerId);

        @Query("SELECT COUNT(so) FROM SubOrder so " +
                        "WHERE so.farmer.id = :farmerId")
        Long countTotalOrders(@Param("farmerId") Long farmerId);

        @Query("SELECT COUNT(DISTINCT o.customer.id) FROM SubOrder so " +
                        "JOIN so.order o " +
                        "WHERE so.farmer.id = :farmerId " +
                        "AND so.createdAt BETWEEN :start AND :end")
        Long countUniqueCustomersByFarmerAndPeriod(
                        @Param("farmerId") Long farmerId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM SubOrder so " +
                        "JOIN so.items oi " +
                        "WHERE so.farmer.id = :farmerId " +
                        "AND so.createdAt BETWEEN :start AND :end")
        Long sumOrderedItemsByFarmerAndPeriod(
                        @Param("farmerId") Long farmerId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT COALESCE(SUM(so.totalAmount), 0) FROM SubOrder so " +
                        "WHERE so.farmer.id = :farmerId " +
                        "AND so.createdAt BETWEEN :start AND :end")
        Double getSalesAmountByPeriod(
                        @Param("farmerId") Long farmerId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        @Query("SELECT COUNT(so) FROM SubOrder so " +
                        "WHERE so.farmer.id = :farmerId " +
                        "AND so.createdAt BETWEEN :start AND :end")
        Long countOrdersByPeriod(
                        @Param("farmerId") Long farmerId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);

        List<SubOrder> findByStatus(com.internal.agro.entity.order.OrderStatus status);
}

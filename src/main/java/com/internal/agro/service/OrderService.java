package com.internal.agro.service;

import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.FarmerOrderStatsResponse;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.OrderStatsResponse;
import com.internal.agro.response.order.SubOrderResponse;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {
    List<OrderResponse> getMyOrders();

    List<SubOrderResponse> getFarmerOrders();

    OrderResponse getOrderById(Long id);

    void updateOrderStatus(Long orderId, String status, String comment);

    void updateSubOrderStatus(Long subOrderId, String status, String comment);

    void completeSubOrder(Long subOrderId);

    void deleteOrder(Long id);

    OrderResponse createOrderWithSubOrders(OrderRequest request);

    OrderStatsResponse getOrderStats();

    void completeOrder(Long orderId);

    boolean hasOrderedProduct(Long productId);
    
    FarmerOrderStatsResponse getFarmerOrderStats(LocalDate startDate, LocalDate endDate);
}

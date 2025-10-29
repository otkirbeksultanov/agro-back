package com.internal.agro.service;

import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.OrderStatsResponse;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request);
    List<OrderResponse> getMyOrders();
    OrderResponse getOrderById(Long id);
    void updateOrderStatus(Long orderId, String status, String comment);
    void deleteOrder(Long id);
    OrderResponse createOrderFromCart(String comment);
    OrderStatsResponse getOrderStats();
}

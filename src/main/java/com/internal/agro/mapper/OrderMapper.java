package com.internal.agro.mapper;

import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderHistory;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.OrderHistoryResponse;
import com.internal.agro.response.order.OrderItemResponse;
import com.internal.agro.response.order.OrderResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "CREATED")
    @Mapping(target = "paymentStatus", constant = "PENDING")
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "history", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "farmer", ignore = true)
    Order toEntity(OrderRequest request);

    @Mapping(target = "items", source = "items")
    @Mapping(target = "history", source = "history")
    OrderResponse toResponse(Order entity);

    List<OrderResponse> toResponseList(List<Order> orders);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productTitle", source = "product.title")
    @Mapping(target = "farmerId", source = "farmer.id")
    @Mapping(target = "farmerName", source = "farmer.farmName")
    OrderItemResponse toItemResponse(OrderItem entity);

    List<OrderItemResponse> toItemResponseList(List<OrderItem> items);

    OrderHistoryResponse toHistoryResponse(OrderHistory entity);
    List<OrderHistoryResponse> toHistoryResponseList(List<OrderHistory> history);
}

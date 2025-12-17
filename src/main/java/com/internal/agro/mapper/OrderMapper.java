package com.internal.agro.mapper;

import com.internal.agro.entity.order.Order;
import com.internal.agro.entity.order.OrderHistory;
import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.entity.order.SubOrder;
import com.internal.agro.request.order.OrderRequest;
import com.internal.agro.response.order.OrderHistoryResponse;
import com.internal.agro.response.order.OrderItemResponse;
import com.internal.agro.response.order.OrderResponse;
import com.internal.agro.response.order.SubOrderResponse;
import org.mapstruct.*;

import java.util.List;
@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "CREATED")
    @Mapping(target = "paymentStatus", constant = "PENDING")
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "history", ignore = true)
    Order toEntity(OrderRequest request);

    @Mapping(target = "subOrders", source = "subOrders")
    @Mapping(target = "history", source = "history")
    OrderResponse toResponse(Order order);

    List<OrderResponse> toResponseList(List<Order> orders);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productTitle", source = "product.title")
    @Mapping(target = "farmerId", expression = "java(entity.getSubOrder().getFarmer().getId())")
    @Mapping(target = "farmerName", expression = "java(entity.getSubOrder().getFarmer().getFarmName())")
    OrderItemResponse toItemResponse(OrderItem entity);

    List<OrderItemResponse> toItemResponseList(List<OrderItem> items);

    @Mapping(target = "items", source = "items")
    @Mapping(target = "farmer", source = "farmer")
    SubOrderResponse toSubOrderResponse(SubOrder subOrder);

    List<SubOrderResponse> toSubOrderResponseList(List<SubOrder> subOrders);

    OrderHistoryResponse toHistoryResponse(OrderHistory entity);
    List<OrderHistoryResponse> toHistoryResponseList(List<OrderHistory> history);
}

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
    @Mapping(target = "deliveryAddress", expression = "java(formatAddress(order.getShippingAddress()))")
    @Mapping(target = "deliveryPrice", expression = "java(calculateTotalDeliveryPrice(order))")
    OrderResponse toResponse(Order order);

    default String formatAddress(com.internal.agro.entity.customer.Address address) {
        if (address == null)
            return null;
        // Use fullAddress if available, otherwise build from parts
        if (address.getFullAddress() != null && !address.getFullAddress().isEmpty()) {
            return address.getFullAddress();
        }
        StringBuilder sb = new StringBuilder();
        if (address.getCity() != null)
            sb.append(address.getCity());
        if (address.getStreet() != null) {
            if (sb.length() > 0)
                sb.append(", ");
            sb.append(address.getStreet());
        }
        if (address.getHouse() != null) {
            if (sb.length() > 0)
                sb.append(" ");
            sb.append(address.getHouse());
        }
        if (address.getApartment() != null) {
            if (sb.length() > 0)
                sb.append(", кв. ");
            sb.append(address.getApartment());
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    default Double calculateTotalDeliveryPrice(Order order) {
        if (order.getSubOrders() == null || order.getSubOrders().isEmpty())
            return 0.0;
        return order.getSubOrders().stream()
                .mapToDouble(so -> so.getDeliveryPrice() != null ? so.getDeliveryPrice() : 0.0)
                .sum();
    }

    List<OrderResponse> toResponseList(List<Order> orders);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productTitle", source = "product.title")
    @Mapping(target = "productImage", expression = "java(entity.getProduct().getImages() != null && !entity.getProduct().getImages().isEmpty() ? entity.getProduct().getImages().get(0).getUrl() : null)")
    @Mapping(target = "unitType", source = "product.unit")
    @Mapping(target = "farmerId", expression = "java(entity.getSubOrder().getFarmer().getId())")
    @Mapping(target = "farmerName", expression = "java(entity.getSubOrder().getFarmer().getFarmName())")
    @Mapping(target = "isPreorder", source = "isPreorder")
    @Mapping(target = "estimatedDelivery", source = "estimatedDelivery")
    OrderItemResponse toItemResponse(OrderItem entity);

    List<OrderItemResponse> toItemResponseList(List<OrderItem> items);

    @Mapping(target = "items", source = "items")
    @Mapping(target = "farmer", source = "farmer")
    SubOrderResponse toSubOrderResponse(SubOrder subOrder);

    List<SubOrderResponse> toSubOrderResponseList(List<SubOrder> subOrders);

    OrderHistoryResponse toHistoryResponse(OrderHistory entity);

    List<OrderHistoryResponse> toHistoryResponseList(List<OrderHistory> history);
}

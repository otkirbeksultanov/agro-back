package com.internal.agro.mapper;

import com.internal.agro.entity.order.OrderItem;
import com.internal.agro.response.order.OrderItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productTitle", source = "product.title")
    @Mapping(target = "farmerId", source = "product.farmer.id")
    @Mapping(target = "farmerName", source = "product.farmer.farmName")
    @Mapping(target = "productImage", source = "product.mainImage")
    @Mapping(target = "unitType", source = "product.unit")
    OrderItemResponse toResponse(OrderItem orderItem);

    List<OrderItemResponse> toResponseList(List<OrderItem> orderItems);
}

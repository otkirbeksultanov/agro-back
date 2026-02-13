package com.internal.agro.mapper;

import com.internal.agro.entity.cart.Cart;
import com.internal.agro.entity.cart.CartItem;
import com.internal.agro.response.CartItemResponse;
import com.internal.agro.response.CartResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {FarmerInfoDtoMapper.class, ProductLogisticsMapper.class})
public interface CartMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.slug", target = "productSlug")
    @Mapping(source = "product.title", target = "productTitle")
    @Mapping(source = "product.mainImage", target = "productImage")
    @Mapping(source = "product.unit", target = "unit")
    @Mapping(source = "product.price", target = "basePrice")
    @Mapping(source = "product.farmer", target = "farmerInfo")
    @Mapping(source = "product.logistics", target = "logistics")
    @Mapping(target = "discountPercent", expression = "java(item.getProduct().getPrice() > item.getPriceAtAddition() ? (double) Math.round((1 - item.getPriceAtAddition() / item.getProduct().getPrice()) * 100) : 0.0)")
    @Mapping(target = "subtotal", expression = "java(item.getSubtotal())")
    @Mapping(target = "availableQuantity", expression = "java(item.getProduct().getStockQuantity())")
    @Mapping(target = "outOfStock",
            expression = "java(item.getProduct().getStockQuantity() == 0 || item.getQuantity() > item.getProduct().getStockQuantity())")
    CartItemResponse toCartItemResponse(CartItem item);

    List<CartItemResponse> toCartItemResponseList(List<CartItem> items);

    @Mapping(target = "items", expression = "java(toCartItemResponseList(cart.getItems()))")
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    @Mapping(target = "status", expression = "java(cart.getStatus())")
    CartResponse toCartResponse(Cart cart);
}

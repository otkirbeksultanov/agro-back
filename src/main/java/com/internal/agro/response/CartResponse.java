package com.internal.agro.response;

import com.internal.agro.entity.cart.CartStatus;
import lombok.Data;

import java.util.List;

@Data
public class CartResponse {
    private Long id;
    private Double totalPrice;
    private Double totalBasePrice;
    private Double totalDiscount;
    private List<CartItemResponse> items;
    private CartStatus status;
    private Boolean hasOutOfStock;
    private Double deliveryPrice;
}

package com.internal.agro.response;


import com.internal.agro.entity.product.UnitType;
import lombok.Data;

@Data
public class CartItemResponse {
    private Long id;
    private Long productId;
    private String productSlug;
    private String productTitle;
    private String productImage;
    private Double priceAtAddition;
    private UnitType unit;
    private Integer quantity;
    private Double subtotal;
    private Integer availableQuantity;
    private Boolean outOfStock;
}

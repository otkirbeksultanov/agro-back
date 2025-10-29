package com.internal.agro.response;


import lombok.Data;

@Data
public class CartItemResponse {
    private Long id;
    private Long productId;
    private String productSlug;
    private String productTitle;
    private String productImage;
    private Double priceAtAddition;
    private Integer quantity;
    private Double subtotal;
}

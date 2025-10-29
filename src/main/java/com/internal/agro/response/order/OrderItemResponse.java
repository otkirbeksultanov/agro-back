package com.internal.agro.response.order;

import lombok.Data;

@Data
public class OrderItemResponse {
    private Long id;
    private Long productId;
    private String productTitle;
    private Long farmerId;
    private String farmerName;
    private Integer quantity;
    private Double priceAtOrder;
    private Double subtotal;
}


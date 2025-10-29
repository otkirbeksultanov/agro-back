package com.internal.agro.request;

import lombok.Data;

@Data
public class UpdateCartItemRequest {
    private Long productId;
    private Integer quantity;
}


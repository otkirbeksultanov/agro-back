package com.internal.agro.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProductRatingRequest {
    private Integer rating;
    private String comment;
    private Long productId;
}


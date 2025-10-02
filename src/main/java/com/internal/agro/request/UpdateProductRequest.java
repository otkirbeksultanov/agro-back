package com.internal.agro.request;

import com.internal.agro.entity.product.UnitType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProductRequest {

    private String title;

    private String shortDescription;

    private String description;

    @Positive(message = "Price must be greater than 0")
    private Double price;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    @Min(value = 1, message = "Minimum order quantity must be at least 1")
    private Integer minOrderQuantity;

    private UnitType unit;

    private String sku;

    private String barcode;

    private String originRegion;

    private String originCity;

    private Boolean deliveryAvailable;

    private List<Long> categoryIds;
}


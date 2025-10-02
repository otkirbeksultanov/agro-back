package com.internal.agro.request;

import com.internal.agro.entity.product.UnitType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String shortDescription;

    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    @Min(value = 1, message = "Minimum order quantity must be at least 1")
    private Integer minOrderQuantity = 1;

    @NotNull(message = "Unit is required")
    private UnitType unit;

    @NotNull(message = "SKU is required")
    private String sku;

    @NotNull(message = "Barcode is required")
    private String barcode;

    private String originRegion;

    private String originCity;

    private Boolean deliveryAvailable = false;

    @NotEmpty(message = "At least one category must be selected")
    private List<Long> categoryIds;
}

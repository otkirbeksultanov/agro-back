package com.internal.agro.request;

import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.entity.product.UnitType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

    private LocalDate availableFrom;

    @NotNull(message = "Unit is required")
    private UnitType unit;

    @Pattern(regexp = "^[A-Za-z0-9-_]{3,20}$", message = "SKU может содержать только буквы, цифры, дефис и нижнее подчёркивание, длиной 3–20 символов")
    private String sku;

    @Pattern(regexp = "^\\d{8,13}$", message = "Штрихкод должен состоять из 8–13 цифр")
    private String barcode;

    private Boolean deliveryAvailable = false;

    @NotEmpty(message = "At least one category must be selected")
    private List<Long> categoryIds;

    private List<Map<String, String>> additionalInfo;

    private List<CreateProductAttributeRequest> attributeRequests;

    private ProductStatus status = ProductStatus.DRAFT;

    @NotNull(message = "Product type is required")
    private Long productTypeId;

    @NotNull(message = "Listing type is required")
    private Long listingTypeId;

    @NotNull(message = "Logistics information is required")
    private ProductLogisticsRequest logistics;
}

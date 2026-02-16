package com.internal.agro.response;

import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.entity.product.UnitType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String title;
    private String shortDescription;
    private String description;

    private Double price;
    private Double finalPrice;

    private Integer stockQuantity;
    private Integer minOrderQuantity;
    private LocalDate availableFrom;

    private UnitType unit;
    private Boolean deliveryAvailable;

    private Boolean isActive;
    private ProductStatus status;

    private Integer viewsCount;
    private Integer ordersCount;

    private String slug;

    private List<CategoryInfo> categories;
    private List<String> imageUrls;

    private String sku;
    private String barcode;
    private Object additionalInfo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long farmerId;
    private String farmerName;

    private ProductLogisticsResponse logistics;
    private com.internal.agro.dto.ProductTypeDTO productType;
    private com.internal.agro.dto.ListingTypeDTO listingType;
}

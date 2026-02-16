package com.internal.agro.response;

import com.internal.agro.dto.FarmerInfoDto;
import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.product.ProductAttribute;
import com.internal.agro.entity.product.ProductStatus;
import com.internal.agro.entity.product.UnitType;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDetailDto {
    private Long id;
    private String title;
    private String shortDescription;
    private String description;
    private Double price;
    private String slug;
    private Double finalPrice;
    private String sku;
    private String barcode;
    private Boolean deliveryAvailable;
    private Boolean isActive;
    private ProductStatus status;
    private Integer stockQuantity;
    private Integer minOrderQuantity;
    private LocalDate availableFrom;
    private UnitType unit;
    private List<ProductImageDto> images;
    private Object additionalInfo;
    private List<ProductAttributeDto> attributes;
    private List<CategoryInfo> categories;
    private Double averageRating;
    private FarmerProfileDto productFarmer;
    private com.internal.agro.dto.ProductTypeDTO productType;
    private com.internal.agro.dto.ListingTypeDTO listingType;
}

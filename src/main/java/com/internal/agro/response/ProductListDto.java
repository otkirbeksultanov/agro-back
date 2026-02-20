package com.internal.agro.response;

import com.internal.agro.entity.product.UnitType;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductListDto {
    private Long id;
    private String title;
    private Double price;
    private Double finalPrice;
    private String mainImage;
    private String slug;
    private Double averageRating;
    private UnitType unit;
    private String sku;
    private Integer stockQuantity;
    private Integer minOrderQuantity;
    private LocalDate availableFrom;
    private List<CategoryInfo> categories;
    private String farmName;
    private Long farmerId;
}

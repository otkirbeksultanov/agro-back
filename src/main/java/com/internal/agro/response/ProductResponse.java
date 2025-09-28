package com.internal.agro.response;

import com.internal.agro.entity.product.UnitType;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String title;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private UnitType unit;
    private Boolean isActive;

    private List<CategoryInfo> categories;
    private List<String> imageUrls;
}

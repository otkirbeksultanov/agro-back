package com.internal.agro.dto;

import com.internal.agro.response.ProductListDto;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoryProductsDto {
    private Long categoryId;
    private String categoryName;
    private List<ProductListDto> products;
}

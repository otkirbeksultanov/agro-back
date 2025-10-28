package com.internal.agro.response;

import lombok.*;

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
}

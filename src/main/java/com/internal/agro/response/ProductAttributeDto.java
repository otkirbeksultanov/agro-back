package com.internal.agro.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductAttributeDto {
    private String name;
    private String value;
    private String unit;
}

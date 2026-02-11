package com.internal.agro.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingTypeDTO {
    private Long id;
    private String code;
    private String name;
}

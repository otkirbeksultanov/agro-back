package com.internal.agro.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeDefinitionDTO {

    private Long id;

    private String name;

    private String unit;

    private String inputType;

    private boolean isRequired;

    private java.util.List<String> options;

    private Long productTypeId;
}


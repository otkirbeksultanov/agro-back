package com.internal.agro.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryWithAttributesDTO {
    private Long id;
    private String name;
    private Long parentId;
    private List<AttributeDefinitionDTO> attributes;
}

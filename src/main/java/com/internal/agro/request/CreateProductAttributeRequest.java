package com.internal.agro.request;

import lombok.Data;

@Data
public class CreateProductAttributeRequest {
    private Long attributeDefinitionId;
    private String value;
}

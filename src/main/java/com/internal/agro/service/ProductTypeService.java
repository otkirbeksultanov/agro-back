package com.internal.agro.service;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.dto.ProductTypeDTO;
import java.util.List;

public interface ProductTypeService {
    List<ProductTypeDTO> getAll();
    List<AttributeDefinitionDTO> getAttributesByProductTypeId(Long productTypeId);
}

package com.internal.agro.controller;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.dto.ProductTypeDTO;
import com.internal.agro.service.ProductTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/product-types")
@RequiredArgsConstructor
public class ProductTypeController {

    private final ProductTypeService productTypeService;

    @GetMapping
    public List<ProductTypeDTO> getAll() {
        return productTypeService.getAll();
    }

    @GetMapping("/{id}/attributes")
    public List<AttributeDefinitionDTO> getAttributes(@PathVariable Long id) {
        return productTypeService.getAttributesByProductTypeId(id);
    }
}

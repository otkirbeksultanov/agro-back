package com.internal.agro.controller;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.dto.CategoryDto;
import com.internal.agro.dto.CategoryTreeDto;
import com.internal.agro.dto.CategoryWithAttributesDTO;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.AttributeDefinition;
import com.internal.agro.mapper.AttributeDefinitionMapper;
import com.internal.agro.mapper.CategoryMapper;
import com.internal.agro.request.CreateCategoryDto;
import com.internal.agro.response.CategoryInfo;
import com.internal.agro.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;
    private final AttributeDefinitionMapper attributeMapper;

    @GetMapping
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(categoryMapper.toDtoList(categoryService.getCategoryList()));
    }

    @GetMapping("/top")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<CategoryInfo>> getTopCategoryList() {
        return ResponseEntity.ok(categoryMapper.toInfo(categoryService.getTopCategories()));
    }

    @GetMapping("/list")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<List<CategoryInfo>> getCategoryList() {
        return ResponseEntity.ok(categoryMapper.toInfo(categoryService.getCategoryList()));
    }

    @GetMapping("/list/with-attributes")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<CategoryWithAttributesDTO>> getCategoryListWithAttributes() {
        List<Category> categories = categoryService.getCategoryList();

        List<CategoryWithAttributesDTO> result = categories.stream()
                .map(cat -> CategoryWithAttributesDTO.builder()
                        .id(cat.getId())
                        .name(cat.getName())
                        .parentId(cat.getParentCategory() != null ? cat.getParentCategory().getId() : null)
                        .attributes(attributeMapper.toDTOListFromSet(cat.getAttributeDefinitions()))
                        .build())
                .toList();

        return ResponseEntity.ok(result);
    }

    @PostMapping("/attributes")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<List<AttributeDefinitionDTO>> getAttributesByCategoryIds(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }

        Set<AttributeDefinition> uniqueAttributes = categoryService.getAttributesByCategoryIds(ids);
        List<AttributeDefinitionDTO> dtos = attributeMapper.toDTOListFromSet(uniqueAttributes);

        return ResponseEntity.ok(dtos);
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryInfo> addCategory(@ModelAttribute CreateCategoryDto categoryDto) {
        Category saved = categoryService.addCategory(categoryDto);
        return ResponseEntity.ok(categoryMapper.toInfo(saved));
    }

    @GetMapping("/tree")
    @PreAuthorize("permitAll()")
    public ResponseEntity<List<CategoryTreeDto>> getCategoryTree() {
        List<CategoryTreeDto> tree = categoryService.getCategoryTree();
        return ResponseEntity.ok(tree);
    }
}

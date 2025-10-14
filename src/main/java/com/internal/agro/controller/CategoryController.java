package com.internal.agro.controller;

import com.internal.agro.dto.CategoryDto;
import com.internal.agro.entity.category.Category;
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

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(categoryMapper.toDtoList(categoryService.getCategoryList()));
    }

    @GetMapping("/list")
    public ResponseEntity<List<CategoryInfo>> getCategoryList() {
        return ResponseEntity.ok(categoryMapper.toInfo(categoryService.getCategoryList()));
    }

    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryInfo> addCategory(@ModelAttribute CreateCategoryDto categoryDto) {
        Category saved = categoryService.addCategory(categoryDto);
        return ResponseEntity.ok(categoryMapper.toInfo(saved));
    }
}

package com.internal.agro.service.implementations;

import com.internal.agro.dto.CategoryDto;
import com.internal.agro.dto.CategoryTreeDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.AttributeDefinition;
import com.internal.agro.mapper.CategoryMapper;
import com.internal.agro.repository.CategoryRepository;
import com.internal.agro.request.CreateCategoryDto;
import com.internal.agro.response.CategoryInfo;
import com.internal.agro.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final MinioService minioService;
    private final CategoryMapper categoryMapper;

    public List<Category> getCategoryList() {
        return categoryRepository.findAll();
    }

    public List<Category> getTopCategories() {
        return categoryRepository.findTop5ByProductCountNative();
    }

    public Category addCategory(CreateCategoryDto categoryDto) {
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setIsActive(categoryDto.getIsActive() != null ? categoryDto.getIsActive() : true);

        if (categoryDto.getParentId() != null) {
            Category parent = categoryRepository.findById(categoryDto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found"));
            category.setParentCategory(parent);
        }

        if (categoryDto.getImage() != null && !categoryDto.getImage().isEmpty()) {
            String imageUrl = minioService.uploadFile(categoryDto.getImage(), "category-images");
            category.setImageUrl(imageUrl);
        }

        return categoryRepository.save(category);
    }

    public Set<AttributeDefinition> getAttributesByCategoryIds(List<Long> categoryIds) {
        List<Category> categories = categoryRepository.findAllById(categoryIds);
        return categories.stream()
                .flatMap(cat -> cat.getAttributeDefinitions().stream())
                .collect(Collectors.toSet());
    }

    public List<CategoryTreeDto> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAll();
        return categoryMapper.toTree(allCategories);
    }

}

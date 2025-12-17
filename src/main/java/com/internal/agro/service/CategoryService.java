package com.internal.agro.service;

import com.internal.agro.dto.AttributeDefinitionDTO;
import com.internal.agro.dto.CategoryDto;
import com.internal.agro.dto.CategoryTreeDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.AttributeDefinition;
import com.internal.agro.request.CreateCategoryDto;
import com.internal.agro.response.CategoryInfo;

import java.util.List;
import java.util.Set;

public interface CategoryService {
    List<Category> getCategoryList();
    List<Category> getTopCategories();
    Category addCategory(CreateCategoryDto categoryDto);
    Set<AttributeDefinition> getAttributesByCategoryIds(List<Long> categoryIds);
    List<CategoryTreeDto> getCategoryTree();
}

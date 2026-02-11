package com.internal.agro.service;

import com.internal.agro.dto.CategoryDto;
import com.internal.agro.dto.CategoryTreeDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.request.CreateCategoryDto;
import com.internal.agro.response.CategoryInfo;

import java.util.List;

public interface CategoryService {
    List<Category> getCategoryList();
    List<Category> getTopCategories();
    Category addCategory(CreateCategoryDto categoryDto);
    List<CategoryTreeDto> getCategoryTree();
}

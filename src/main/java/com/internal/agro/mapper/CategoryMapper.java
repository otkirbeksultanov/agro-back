package com.internal.agro.mapper;

import com.internal.agro.dto.CategoryDto;
import com.internal.agro.dto.CategoryTreeDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.response.CategoryInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryMapper INSTANCE = Mappers.getMapper(CategoryMapper.class);

    @Mapping(target = "parentId", source = "parentCategory.id")
    CategoryDto toDto(Category category);

    @Mapping(target = "parentCategory", expression = "java(parentIdToCategory(dto.getParentId()))")
    Category toEntity(CategoryDto dto);

    CategoryInfo toInfo(Category category);

    List<CategoryDto> toDtoList(List<Category> categories);
    List<CategoryInfo> toInfo(List<Category> categories);

    default Category parentIdToCategory(Long parentId) {
        if (parentId == null) {
            return null;
        }
        Category category = new Category();
        category.setId(parentId);
        return category;
    }

    default CategoryTreeDto toTreeDto(Category category, List<Category> allCategories) {
        CategoryTreeDto dto = CategoryTreeDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .isActive(category.getIsActive())
                .build();

        List<CategoryTreeDto> children = allCategories.stream()
                .filter(c -> c.getParentCategory() != null && c.getParentCategory().getId().equals(category.getId()))
                .map(c -> toTreeDto(c, allCategories))
                .toList();

        dto.setChildren(children);
        return dto;
    }

    default List<CategoryTreeDto> toTree(List<Category> categories) {
        List<Category> roots = categories.stream()
                .filter(c -> c.getParentCategory() == null)
                .toList();

        return roots.stream()
                .map(root -> toTreeDto(root, categories))
                .toList();
    }
}


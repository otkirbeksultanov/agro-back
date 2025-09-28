package com.internal.agro.mapper;

import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.Product;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.response.CategoryInfo;
import com.internal.agro.response.ProductResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(CreateProductRequest request);
    ProductResponse toResponse(Product product);

    default List<CategoryInfo> toCategoryInfoList(List<Category> categories) {
        if (categories == null) return List.of();
        return categories.stream()
                .map(cat -> new CategoryInfo(cat.getId(), cat.getName()))
                .toList();
    }
}

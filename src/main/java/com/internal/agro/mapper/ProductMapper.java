package com.internal.agro.mapper;

import com.internal.agro.dto.DiscountInfo;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.product.Discount;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.CategoryInfo;
import com.internal.agro.response.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(CreateProductRequest request);

    @Mapping(target = "finalPrice", expression = "java(product.getFinalPrice())")
    @Mapping(target = "categories", expression = "java(toCategoryInfoList(product.getCategories()))")
    @Mapping(target = "imageUrls", expression = "java(toImageUrlList(product.getImages()))")
    @Mapping(target = "activeDiscounts", expression = "java(toDiscountInfoList(product.getDiscounts()))")
    ProductResponse toResponse(Product product);

    void updateProductFromDto(UpdateProductRequest dto, @MappingTarget Product product);

    default List<CategoryInfo> toCategoryInfoList(List<Category> categories) {
        if (categories == null) return List.of();
        return categories.stream()
                .map(cat -> new CategoryInfo(cat.getId(), cat.getName()))
                .toList();
    }

    default List<String> toImageUrlList(List<ProductImage> images) {
        if (images == null) return List.of();
        return images.stream()
                .map(ProductImage::getUrl)
                .toList();
    }

    default List<DiscountInfo> toDiscountInfoList(List<Discount> discounts) {
        if (discounts == null) return List.of();
        LocalDateTime now = LocalDateTime.now();
        return discounts.stream()
                .filter(d -> d.getStartDate().isBefore(now) && d.getEndDate().isAfter(now))
                .map(d -> new DiscountInfo(d.getDiscountPercent(), d.getStartDate(), d.getEndDate()))
                .toList();
    }
}


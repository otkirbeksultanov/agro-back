package com.internal.agro.mapper;

import com.internal.agro.dto.CustomerRatingDto;
import com.internal.agro.dto.CustomerRatingProductDto;
import com.internal.agro.dto.ProductRatingDto;
import com.internal.agro.dto.SimpleCustomerDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.entity.product.ProductRating;
import com.internal.agro.entity.product.ProductRatingImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductRatingMapper {

    @Mapping(target = "customer", expression = "java(toSimpleCustomerDto(rating.getCustomer()))")
    @Mapping(target = "images", expression = "java(toImageUrlList(rating.getImages()))")
    @Mapping(target = "createdAt", expression = "java(rating.getCreatedAt())")
    @Mapping(target = "farmerReply", source = "farmerReply")
    @Mapping(target = "farmerReplyAt", source = "farmerReplyAt")
    ProductRatingDto toDto(ProductRating rating);


    default SimpleCustomerDto toSimpleCustomerDto(CustomerProfile customer) {
        if (customer == null) return null;
        return SimpleCustomerDto.builder()
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .avatarUrl(customer.getAvatarUrl())
                .build();
    }

    default List<String> toImageUrlList(List<ProductRatingImage> images) {
        if (images == null) return List.of();
        return images.stream()
                .map(ProductRatingImage::getImageUrl)
                .toList();
    }

    List<ProductRatingDto> toDtoList(List<ProductRating> ratings);

    @Mapping(target = "productDto", expression = "java(toCustomerRatingProductDto(rating.getProduct()))")
    @Mapping(target = "images", expression = "java(toImageUrlList(rating.getImages()))")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "rating", source = "rating")
    @Mapping(target = "comment", source = "comment")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "farmerReply", source = "farmerReply")
    @Mapping(target = "farmerReplyAt", source = "farmerReplyAt")
    CustomerRatingDto toCustomerDto(ProductRating rating);


    default CustomerRatingProductDto toCustomerRatingProductDto(Product product) {
        if (product == null) return null;

        String mainImageUrl = null;
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            mainImageUrl = product.getImages().stream()
                    .filter(ProductImage::getIsPrimary)
                    .findFirst()
                    .map(ProductImage::getUrl)
                    .orElse(product.getImages().get(0).getUrl());
        }

        return CustomerRatingProductDto.builder()
                .title(product.getTitle())
                .mainImage(mainImageUrl)
                .slug(product.getSlug())
                .build();
    }
}

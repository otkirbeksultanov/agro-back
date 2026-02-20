package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.entity.product.ProductAttribute;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.request.CreateProductRequest;
import com.internal.agro.request.UpdateProductRequest;
import com.internal.agro.response.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

        Product toEntity(CreateProductRequest request);

        @Mapping(target = "categories", expression = "java(toCategoryInfoList(product.getCategories()))")
        @Mapping(target = "imageUrls", expression = "java(toImageUrlList(product.getImages()))")
        @Mapping(target = "farmerId", source = "farmer.id")
        @Mapping(target = "farmerName", source = "farmer.farmName")
        @Mapping(target = "createdAt", source = "createdAt")
        @Mapping(target = "updatedAt", source = "updatedAt")
        @Mapping(target = "productType", expression = "java(toProductTypeDTO(product.getProductType()))")
        @Mapping(target = "listingType", expression = "java(toListingTypeDTO(product.getListingType()))")
        ProductResponse toResponse(Product product);

        @Mapping(target = "status", source = "status")
        void updateProductFromDto(UpdateProductRequest dto, @MappingTarget Product product);

        default com.internal.agro.dto.ProductTypeDTO toProductTypeDTO(com.internal.agro.entity.product.ProductType entity) {
                if (entity == null) return null;
                return com.internal.agro.dto.ProductTypeDTO.builder()
                        .id(entity.getId())
                        .code(entity.getCode())
                        .name(entity.getName())
                        .build();
        }

        default com.internal.agro.dto.ListingTypeDTO toListingTypeDTO(com.internal.agro.entity.product.ListingType entity) {
                if (entity == null) return null;
                return com.internal.agro.dto.ListingTypeDTO.builder()
                        .id(entity.getId())
                        .code(entity.getCode())
                        .name(entity.getName())
                        .build();
        }

        default List<CategoryInfo> toCategoryInfoList(List<Category> categories) {
                if (categories == null)
                        return List.of();
                return categories.stream()
                                .map(cat -> new CategoryInfo(
                                                cat.getId(),
                                                cat.getName(),
                                                cat.getParentCategory() != null ? cat.getParentCategory().getId()
                                                                : null))
                                .toList();
        }

        default List<String> toImageUrlList(List<ProductImage> images) {
                if (images == null)
                        return List.of();
                return images.stream()
                                .map(ProductImage::getUrl)
                                .toList();
        }

        default List<ProductImageDto> toProductImageDtoList(List<ProductImage> images) {
                if (images == null)
                        return List.of();
                return images.stream()
                        .map(img -> ProductImageDto.builder()
                                .id(img.getId())
                                .url(img.getUrl())
                                .isPrimary(img.getIsPrimary())
                                .build())
                        .toList();
        }

        default ProductListDto toProductListDto(Product product) {
                if (product == null)
                        return null;

                String mainImageUrl = product.getImages().stream()
                                .filter(ProductImage::getIsPrimary)
                                .findFirst()
                                .map(ProductImage::getUrl)
                                .orElse(null);

                return ProductListDto.builder()
                                .id(product.getId())
                                .title(product.getTitle())
                                .price(product.getPrice())
                                .mainImage(mainImageUrl)
                                .finalPrice(product.getFinalPrice() != null ? product.getFinalPrice()
                                                : product.getPrice())
                                .slug(product.getSlug())
                                .sku(product.getSku())
                                .categories(toCategoryInfoList(product.getCategories()))
                                .stockQuantity(product.getStockQuantity())
                                .minOrderQuantity(product.getMinOrderQuantity())
                                .availableFrom(product.getAvailableFrom())
                                .unit(product.getUnit())
                                .averageRating(product.getAverageRating())
                                .farmName(product.getFarmer() != null ? product.getFarmer().getFarmName() : null)
                                .farmerId(product.getFarmer() != null ? product.getFarmer().getId() : null)
                                .build();
        }

        default List<ProductListDto> toProductListDtoList(List<Product> products) {
                if (products == null)
                        return List.of();
                return products.stream()
                                .map(this::toProductListDto)
                                .toList();
        }

        @Mapping(target = "images", expression = "java(toProductImageDtoList(product.getImages()))")
        @Mapping(target = "averageRating", expression = "java(product.getAverageRating())")
        @Mapping(target = "attributes", expression = "java(toAttributeDtoList(product.getAttributes()))")
        @Mapping(target = "categories", expression = "java(toCategoryInfoList(product.getCategories()))")
        @Mapping(target = "slug", source = "slug")
        @Mapping(target = "productFarmer", expression = "java(toFarmerProfileDto(product.getFarmer()))")
        @Mapping(target = "productType", expression = "java(toProductTypeDTO(product.getProductType()))")
        @Mapping(target = "listingType", expression = "java(toListingTypeDTO(product.getListingType()))")
        ProductDetailDto toDetailDto(Product product);

        default List<ProductAttributeDto> toAttributeDtoList(List<ProductAttribute> attributes) {
                if (attributes == null)
                        return List.of();
                return attributes.stream()
                                .map(attr -> new ProductAttributeDto(
                                                attr.getAttributeDefinition() != null
                                                                ? attr.getAttributeDefinition().getName()
                                                                : null,
                                                attr.getValue(),
                                                attr.getAttributeDefinition() != null
                                                                ? attr.getAttributeDefinition().getUnit()
                                                                : null))
                                .toList();
        }

        default FarmerProfileDto toFarmerProfileDto(FarmerProfile farmer) {
                if (farmer == null)
                        return null;

                java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                                .ofPattern("dd.MM.yyyy");
                String memberSince = farmer.getCreatedAt() != null ? farmer.getCreatedAt().format(formatter)
                                : "неизвестно";

                return FarmerProfileDto.builder()
                                .id(farmer.getId())
                                .farmName(farmer.getFarmName())
                                .officialContactFio(farmer.getOfficialContactFio())
                                .contactPhone(farmer.getContactPhone())
                                .contactEmail(farmer.getContactEmail())
                                .farmAddress(farmer.getAddress() != null ? farmer.getAddress().getFullAddress() : farmer.getFarmAddress())
                                .legalStatus(farmer.getLegalStatus())
                                .iinBin(farmer.getIinBin())
                                .isVerified(farmer.isVerified())
                                .verificationStatus(farmer.getVerificationStatus())
                                .avatarUrl(farmer.getAvatarUrl())
                                .description(farmer.getDescription())
                                .facebook(farmer.getFacebook())
                                .instagram(farmer.getInstagram())
                                .twitter(farmer.getTwitter())
                                .linkedin(farmer.getLinkedin())
                                .yearsOfExperience(farmer.getYearsOfExperience())
                                .specialization(farmer.getSpecialization())
                                .farmSize(farmer.getFarmSize())
                                .productionVolume(farmer.getProductionVolume())
                                .certification(farmer.getCertification())
                                .workingHours(farmer.getWorkingHours())
                                .gallery(farmer.getGallery() != null ? List.of(farmer.getGallery().split(","))
                                                : List.of())
                                .regCertificatePath(farmer.getRegCertificatePath())
                                .idDocumentPath(farmer.getIdDocumentPath())
                                .qualityDocsPath(farmer.getQualityDocsPath() != null
                                                ? List.of(farmer.getQualityDocsPath().split(","))
                                                : List.of())
                                .memberSince(memberSince)
                                .build();
        }
}

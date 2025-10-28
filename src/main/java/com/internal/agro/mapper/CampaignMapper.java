package com.internal.agro.mapper;

import com.internal.agro.dto.ProductShortDto;
import com.internal.agro.entity.Campaign;
import com.internal.agro.entity.product.Product;
import com.internal.agro.response.CampaignResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CampaignMapper {

    @Mapping(target = "products", source = "products")
    CampaignResponse toResponse(Campaign campaign);

    List<CampaignResponse> toResponseList(List<Campaign> campaigns);

    default List<ProductShortDto> mapProducts(List<Product> products) {
        if (products == null) return List.of();
        return products.stream()
                .map(p -> ProductShortDto.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .mainImage(p.getMainImage())
                        .build())
                .toList();
    }
}


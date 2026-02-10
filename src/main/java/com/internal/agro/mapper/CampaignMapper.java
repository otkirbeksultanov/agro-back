package com.internal.agro.mapper;

import com.internal.agro.dto.ProductShortDto;
import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.product.Product;
import com.internal.agro.response.CampaignResponse;
import com.internal.agro.response.ProductListDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
@Mapper(componentModel = "spring")
public interface CampaignMapper {

    @Mapping(target = "products", source = "products")
    @Mapping(target = "active", source = "active")
    @Mapping(target = "type", source = "type")
    CampaignResponse toResponse(Campaign campaign);

    List<CampaignResponse> toResponseList(List<Campaign> campaigns);

    @Mapping(target = "status", source = "status")
    @Mapping(target = "campaign", source = "campaign")
    com.internal.agro.response.CampaignInvitationResponse toInvitationResponse(com.internal.agro.entity.campaign.CampaignInvitation invitation);

    List<com.internal.agro.response.CampaignInvitationResponse> toInvitationResponseList(List<com.internal.agro.entity.campaign.CampaignInvitation> invitations);

    default List<ProductListDto> mapProducts(List<Product> products) {
        if (products == null) return List.of();
        // This is a placeholder, usually we would inject ProductMapper or handle manually
        return products.stream()
                .map(this::toProductListDto)
                .toList();
    }

    private ProductListDto toProductListDto(Product p) {
        if (p == null) return null;
        return ProductListDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .price(p.getPrice())
                .finalPrice(p.getFinalPrice())
                .mainImage(p.getMainImage())
                .slug(p.getSlug())
                .averageRating(p.getAverageRating())
                .unit(p.getUnit())
                .sku(p.getSku())
                .stockQuantity(p.getStockQuantity())
                .farmName(p.getFarmer() != null ? p.getFarmer().getFarmName() : null)
                .farmerId(p.getFarmer() != null ? p.getFarmer().getId() : null)
                .build();
    }
}

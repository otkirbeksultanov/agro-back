package com.internal.agro.mapper;

import com.internal.agro.dto.ProductShortDto;
import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.product.Product;
import com.internal.agro.response.CampaignResponse;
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

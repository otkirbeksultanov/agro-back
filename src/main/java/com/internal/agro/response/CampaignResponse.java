package com.internal.agro.response;

import com.internal.agro.dto.ProductShortDto;
import com.internal.agro.entity.campaign.CampaignType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CampaignResponse {
    private Long id;
    private String name;
    private String shortDescription;
    private String imageUrl;
    private Double discountPercent;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean active;
    private CampaignType type;

    private List<ProductShortDto> products;
}

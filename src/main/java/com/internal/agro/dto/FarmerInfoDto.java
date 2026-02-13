package com.internal.agro.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FarmerInfoDto {
    private Long id;
    private String userId;

    private String officialContactFio;
    private String farmName;

    private String contactEmail;
    private String contactPhone;
    private String avatarUrl;
    private AddressDto address;
}

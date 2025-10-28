package com.internal.agro.request.farmer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileAddressUpdateRequest {
    private String address;
    private Double latitude;
    private Double longitude;
    private String region;
    private String city;
    private String postalCode;
}


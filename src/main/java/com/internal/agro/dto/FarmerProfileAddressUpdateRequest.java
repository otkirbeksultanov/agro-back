package com.internal.agro.dto;

import lombok.Data;

@Data
public class FarmerProfileAddressUpdateRequest {
    private String farmAddress;
    private String iinBin;
    private String bankName;
    private String ibanNumber;
    private String latitude;
    private String longitude;
    
    private String city;
    private String district;
    private String street;
    private String house;
}

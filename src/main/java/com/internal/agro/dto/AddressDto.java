package com.internal.agro.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddressDto {
    private Long id;

    private String city;
    private String district;
    private String street;
    private String house;
    private String apartment;
    private String entrance;
    private String floor;

    private String fullAddress;

    private String notes;

    private String latitude;
    private String longitude;

    @JsonProperty("default")
    private boolean isDefault;
}

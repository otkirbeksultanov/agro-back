package com.internal.agro.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddressDto {
    private Long id;
    private String street;
    private String notes;
    private String longitude;
    private String latitude;
    @JsonProperty("default")
    private boolean isDefault;
}

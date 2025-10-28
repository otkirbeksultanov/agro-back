package com.internal.agro.request.farmer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileBasicUpdateRequest {
    private String farmName;
    private String description;

    private String facebook;
    private String twitter;
    private String linkedin;
    private String instagram;
}


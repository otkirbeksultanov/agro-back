package com.internal.agro.request.farmer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileDetailsUpdateRequest {
    private Integer yearsOfExperience;
    private String specialization;
    private String farmSize;
    private String productionVolume;
    private String certification;
    private String workingHours;
}


package com.internal.agro.service;

import com.internal.agro.dto.FarmerProfileDto;
import org.springframework.web.multipart.MultipartFile;

public interface FarmerService {
    FarmerProfileDto createProfile(FarmerProfileDto dto);

    FarmerProfileDto getProfileByUserId(String userId);

    FarmerProfileDto updateProfile(FarmerProfileDto dto);

    FarmerProfileDto updateBasic(String userId, String farmName, String description, String facebook, String twitter,
            String linkedin, String instagram, MultipartFile avatar);

    FarmerProfileDto updateDetails(String userId, Integer yearsOfExperience, String specialization, String farmSize,
            String productionVolume, String certification, String workingHours);

    void deleteProfile(Long id);
}

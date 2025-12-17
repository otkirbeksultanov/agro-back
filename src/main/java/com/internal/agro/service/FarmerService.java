package com.internal.agro.service;

import com.internal.agro.dto.FarmerProfileDto;

public interface FarmerService {
    FarmerProfileDto createProfile(FarmerProfileDto dto);

    FarmerProfileDto getProfileByUserId(String userId);

    FarmerProfileDto updateProfile(FarmerProfileDto dto);

    void deleteProfile(Long id);
}

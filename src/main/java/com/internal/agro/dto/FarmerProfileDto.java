package com.internal.agro.dto;

public record FarmerProfileDto(
        Long id,
        String farmName,
        String description,
        Integer yearsOfExperience,
        String specialization,
        String farmSize,
        String productionVolume,
        String certification,
        String workingHours,
        String address,
        Double latitude,
        Double longitude,
        String region,
        String city,
        String postalCode,
        String userId,
        String avatarUrl,
        String facebook,
        String twitter,
        String linkedin,
        String instagram
) {}

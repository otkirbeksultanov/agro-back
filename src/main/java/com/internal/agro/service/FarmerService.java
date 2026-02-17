package com.internal.agro.service;

import com.internal.agro.dto.FarmerProfileDto;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface FarmerService {
        FarmerProfileDto createProfile(FarmerProfileDto dto);

        FarmerProfileDto getProfileByUserId(String userId);

        FarmerProfileDto getProfileById(Long id);

        FarmerProfileDto updateProfile(FarmerProfileDto dto);

        FarmerProfileDto updateBasic(String userId, String farmName, String description, String facebook,
                        String twitter,
                        String linkedin, String instagram, MultipartFile avatar);

        FarmerProfileDto updateDetails(String userId, Integer yearsOfExperience, String specialization, String farmSize,
                        String productionVolume, String certification, String workingHours);

        FarmerProfileDto updateAddress(String userId, String farmAddress, String iinBin, String bankName,
                        String ibanNumber, String latitude, String longitude, String city, String district, String street, String house);

        FarmerProfileDto updateGallery(String userId, List<MultipartFile> images);

        FarmerProfileDto updateDocuments(String userId, MultipartFile regCertificate, MultipartFile idDocument,
                        List<MultipartFile> qualityDocs);

        void deleteProfile(Long id);

        List<FarmerProfileDto> getAllVerifiedFarmers();
}

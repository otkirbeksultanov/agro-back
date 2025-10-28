package com.internal.agro.service.implementations;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.request.farmer.FarmerProfileAddressUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileBasicUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileDetailsUpdateRequest;
import com.internal.agro.service.FarmerService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FarmerServiceImpl implements FarmerService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final KeycloakAdminService keycloakAdminService;
    private final SecurityUtils securityUtils;
    private final MinioService minioService;

    @Override
    public FarmerProfile createProfile() {
        String userId = securityUtils.getCurrentUserId();
        FarmerProfile profile = new FarmerProfile();
        profile.setUserId(userId);
        farmerProfileRepository.save(profile);

        keycloakAdminService.addRoleToUser(userId, "FARMER");

        return  profile;
    }

    @Override
    public FarmerProfile getFarmerProfile() {
        String userId = securityUtils.getCurrentUserId();
        return farmerProfileRepository.getByUserId(userId);
    }

    @Override
    public FarmerProfile updateBasicInfo(FarmerProfileBasicUpdateRequest dto, MultipartFile avatar) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        if (avatar != null && !avatar.isEmpty()) {
            try {
                if (farmer.getAvatarUrl() != null) {
                    minioService.deleteFile(farmer.getAvatarUrl());
                }
                String newAvatarUrl = minioService.uploadFile(avatar, "avatars");
                farmer.setAvatarUrl(newAvatarUrl);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при обновлении аватара: " + e.getMessage(), e);
            }
        }

        farmer.setFarmName(dto.getFarmName());
        farmer.setDescription(dto.getDescription());
        farmer.setFacebook(dto.getFacebook());
        farmer.setTwitter(dto.getTwitter());
        farmer.setLinkedin(dto.getLinkedin());
        farmer.setInstagram(dto.getInstagram());

        farmerProfileRepository.save(farmer);
        return farmer;
    }

    @Override
    public FarmerProfile updateDetails(FarmerProfileDetailsUpdateRequest dto) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        farmer.setYearsOfExperience(dto.getYearsOfExperience());
        farmer.setSpecialization(dto.getSpecialization());
        farmer.setFarmSize(dto.getFarmSize());
        farmer.setProductionVolume(dto.getProductionVolume());
        farmer.setCertification(dto.getCertification());
        farmer.setWorkingHours(dto.getWorkingHours());
        farmerProfileRepository.save(farmer);
        return farmer;
    }

    @Override
    public FarmerProfile updateAddress(FarmerProfileAddressUpdateRequest dto) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        farmer.setAddress(dto.getAddress());
        farmer.setLatitude(dto.getLatitude());
        farmer.setLongitude(dto.getLongitude());
        farmer.setRegion(dto.getRegion());
        farmer.setCity(dto.getCity());
        farmer.setPostalCode(dto.getPostalCode());
        farmerProfileRepository.save(farmer);
        return farmer;
    }
}

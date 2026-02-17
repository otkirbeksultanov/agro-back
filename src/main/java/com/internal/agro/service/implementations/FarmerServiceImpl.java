package com.internal.agro.service.implementations;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.mapper.FarmerProfileMapper;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.repository.ProductRatingRepository;
import com.internal.agro.repository.FarmerFollowRepository;
import com.internal.agro.service.FarmerService;
import com.internal.agro.util.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerServiceImpl implements FarmerService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final FarmerProfileMapper farmerProfileMapper;
    private final SecurityUtils securityUtils;
    private final MinioService minioService;
    private final KeycloakAdminService keycloakAdminService;
    private final ProductRepository productRepository;
    private final ProductRatingRepository productRatingRepository;
    private final FarmerFollowRepository farmerFollowRepository;

    @Override
    public FarmerProfileDto createProfile(FarmerProfileDto dto) {
        if (farmerProfileRepository.existsByFarmName(dto.getFarmName())) {
            throw new IllegalArgumentException("Farm name already exists");
        }
        if (farmerProfileRepository.existsByIinBin(dto.getIinBin())) {
            throw new IllegalArgumentException("IIN/BIN already exists");
        }

        dto.setUserId(securityUtils.getCurrentUserId());

        FarmerProfile entity = farmerProfileMapper.toEntity(dto);

        entity.setAvatarUrl("https://test.traffic.com.kz/files/avatars/default-avatar.png");
        entity.setVerified(false);
        entity.setVerificationStatus(FarmerProfile.VerificationStatus.PENDING);
        entity.setCreatedAt(LocalDateTime.now());

        if (dto.getRegCertificateFile() != null) {
            String url = minioService.uploadFile(dto.getRegCertificateFile(), "farmer-reg-certificate");
            entity.setRegCertificatePath(url);
        }

        if (dto.getIdDocumentFile() != null) {
            String url = minioService.uploadFile(dto.getIdDocumentFile(), "farmer-id-documents");
            entity.setIdDocumentPath(url);
        }

        if (dto.getQualityDocsFiles() != null && !dto.getQualityDocsFiles().isEmpty()) {
            List<String> urls = dto.getQualityDocsFiles().stream()
                    .map(file -> minioService.uploadFile(file, "farmer-quality-docs"))
                    .toList();
            entity.setQualityDocsPath(urls.stream().collect(Collectors.joining(",")));
        }

        FarmerProfile saved = farmerProfileRepository.save(entity);

        try {
            keycloakAdminService.addRoleToUser(dto.getUserId(), "FARMER");
        } catch (Exception e) {
            throw new RuntimeException("Failed to assign FARMER role in Keycloak", e);
        }

        return farmerProfileMapper.toDto(saved);
    }

    @Override
    public FarmerProfileDto getProfileByUserId(String userId) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));
        return enrichDto(farmerProfileMapper.toDto(entity), entity.getId());
    }

    @Override
    public FarmerProfileDto getProfileById(Long id) {
        FarmerProfile entity = farmerProfileRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));
        return enrichDto(farmerProfileMapper.toDto(entity), entity.getId());
    }

    private FarmerProfileDto enrichDto(FarmerProfileDto dto, Long farmerId) {
        dto.setFollowersCount(farmerFollowRepository.countByFarmerId(farmerId));
        dto.setProductsCount(productRepository.countByFarmerId(farmerId));
        dto.setReviewsCount(productRatingRepository.countByProduct_Farmer_Id(farmerId));
        dto.setRating(productRatingRepository.getAverageRatingByFarmerId(farmerId));
        return dto;
    }

    @Override
    public FarmerProfileDto updateProfile(FarmerProfileDto dto) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(dto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        entity.setOfficialContactFio(dto.getOfficialContactFio());
        entity.setFarmName(dto.getFarmName());
        entity.setContactPhone(dto.getContactPhone());
        entity.setFarmAddress(dto.getFarmAddress());
        entity.setLegalStatus(dto.getLegalStatus());
        entity.setBankName(dto.getBankName());
        entity.setIbanNumber(dto.getIbanNumber());
        entity.setDescription(dto.getDescription());
        entity.setAvatarUrl(dto.getAvatarUrl());

        entity.setFacebook(dto.getFacebook());
        entity.setTwitter(dto.getTwitter());
        entity.setLinkedin(dto.getLinkedin());
        entity.setInstagram(dto.getInstagram());

        entity.setYearsOfExperience(dto.getYearsOfExperience());
        entity.setSpecialization(dto.getSpecialization());
        entity.setFarmSize(dto.getFarmSize());
        entity.setProductionVolume(dto.getProductionVolume());
        entity.setCertification(dto.getCertification());
        entity.setWorkingHours(dto.getWorkingHours());

        FarmerProfile saved = farmerProfileRepository.save(entity);
        return farmerProfileMapper.toDto(saved);
    }

    @Override
    public FarmerProfileDto updateBasic(String userId, String farmName, String description, String facebook,
            String twitter, String linkedin, String instagram, MultipartFile avatar) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        entity.setFarmName(farmName);
        entity.setDescription(description);
        entity.setFacebook(facebook);
        entity.setTwitter(twitter);
        entity.setLinkedin(linkedin);
        entity.setInstagram(instagram);

        if (avatar != null && !avatar.isEmpty()) {
            String url = minioService.uploadFile(avatar, "farmer-avatars");
            entity.setAvatarUrl(url);
        }

        return farmerProfileMapper.toDto(farmerProfileRepository.save(entity));
    }

    @Override
    public FarmerProfileDto updateDetails(String userId, Integer yearsOfExperience, String specialization,
            String farmSize, String productionVolume, String certification, String workingHours) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        entity.setYearsOfExperience(yearsOfExperience);
        entity.setSpecialization(specialization);
        entity.setFarmSize(farmSize);
        entity.setProductionVolume(productionVolume);
        entity.setCertification(certification);
        entity.setWorkingHours(workingHours);

        return farmerProfileMapper.toDto(farmerProfileRepository.save(entity));
    }

    @Override
    public FarmerProfileDto updateAddress(String userId, String farmAddress, String iinBin, String bankName,
            String ibanNumber, String latitude, String longitude, String city, String district, String street, String house) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        entity.setFarmAddress(farmAddress);
        entity.setIinBin(iinBin);
        entity.setBankName(bankName);
        entity.setIbanNumber(ibanNumber);

        if (entity.getAddress() == null) {
            entity.setAddress(new com.internal.agro.entity.farmer.FarmerAddress());
        }

        com.internal.agro.entity.farmer.FarmerAddress addr = entity.getAddress();
        addr.setFullAddress(farmAddress);
        
        if (latitude != null) addr.setLatitude(Double.parseDouble(latitude));
        if (longitude != null) addr.setLongitude(Double.parseDouble(longitude));
        
        addr.setCity(city != null ? city : "Unknown"); 
        addr.setStreet(street != null ? street : "Unknown");
        addr.setDistrict(district);

        return farmerProfileMapper.toDto(farmerProfileRepository.save(entity));
    }

    @Override
    public FarmerProfileDto updateGallery(String userId, List<MultipartFile> images) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        if (images != null && !images.isEmpty()) {
            List<String> urls = images.stream()
                    .map(img -> minioService.uploadFile(img, "farmer-gallery"))
                    .collect(Collectors.toList());

            String existingGallery = entity.getGallery();
            String newGallery;
            if (existingGallery == null || existingGallery.isEmpty()) {
                newGallery = String.join(",", urls);
            } else {
                newGallery = existingGallery + "," + String.join(",", urls);
            }
            entity.setGallery(newGallery);
        }

        return farmerProfileMapper.toDto(farmerProfileRepository.save(entity));
    }

    @Override
    public FarmerProfileDto updateDocuments(String userId, MultipartFile regCertificate, MultipartFile idDocument,
            List<MultipartFile> qualityDocs) {
        FarmerProfile entity = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Profile not found"));

        if (regCertificate != null && !regCertificate.isEmpty()) {
            String url = minioService.uploadFile(regCertificate, "farmer-reg-certificate");
            entity.setRegCertificatePath(url);
        }

        if (idDocument != null && !idDocument.isEmpty()) {
            String url = minioService.uploadFile(idDocument, "farmer-id-documents");
            entity.setIdDocumentPath(url);
        }

        if (qualityDocs != null && !qualityDocs.isEmpty()) {
            List<String> urls = qualityDocs.stream()
                    .map(file -> minioService.uploadFile(file, "farmer-quality-docs"))
                    .toList();

            String existingDocs = entity.getQualityDocsPath();
            String newDocs;
            if (existingDocs == null || existingDocs.isEmpty()) {
                newDocs = urls.stream().collect(Collectors.joining(","));
            } else {
                newDocs = existingDocs + "," + urls.stream().collect(Collectors.joining(","));
            }
            entity.setQualityDocsPath(newDocs);
        }

        return farmerProfileMapper.toDto(farmerProfileRepository.save(entity));
    }

    @Override
    public void deleteProfile(Long id) {
        farmerProfileRepository.deleteById(id);
    }

    @Override
    public List<FarmerProfileDto> getAllVerifiedFarmers() {
        return farmerProfileRepository.findByVerificationStatusOrderByFarmNameAsc(FarmerProfile.VerificationStatus.APPROVED)
                .stream()
                .map(entity -> enrichDto(farmerProfileMapper.toDto(entity), entity.getId()))
                .collect(Collectors.toList());
    }
}

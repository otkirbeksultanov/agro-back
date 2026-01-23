package com.internal.agro.service.implementations;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.mapper.FarmerProfileMapper;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.service.FarmerService;
import com.internal.agro.util.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

        entity.setAvatarUrl("https://minio.test.traffic.com.kz/files/avatars/default-avatar.png");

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
        return farmerProfileMapper.toDto(entity);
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

        FarmerProfile saved = farmerProfileRepository.save(entity);
        return farmerProfileMapper.toDto(saved);
    }

    @Override
    public void deleteProfile(Long id) {
        farmerProfileRepository.deleteById(id);
    }
}

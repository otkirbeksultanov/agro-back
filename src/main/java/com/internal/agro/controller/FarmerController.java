package com.internal.agro.controller;

import com.internal.agro.dto.FarmerProfileAddressUpdateRequest;
import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.service.FarmerService;
import com.internal.agro.request.farmer.FarmerProfileBasicUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileDetailsUpdateRequest;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/farmer")
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;
    private final SecurityUtils securityUtils;

    @GetMapping("/profile")
    public ResponseEntity<FarmerProfileDto> getFarmerProfile() {
        String id = securityUtils.getCurrentUserId();
        FarmerProfileDto farmerProfileDto = farmerService.getProfileByUserId(id);
        return ResponseEntity.ok(farmerProfileDto);
    }

    @GetMapping("/all")
    public ResponseEntity<List<FarmerProfileDto>> getAllVerifiedFarmers() {
        return ResponseEntity.ok(farmerService.getAllVerifiedFarmers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FarmerProfileDto> getFarmerProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(farmerService.getProfileById(id));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FarmerProfileDto> createProfile(
            @RequestPart("data") FarmerProfileDto dto,
            @RequestPart("regCertificateFile") MultipartFile regCertificateFile,
            @RequestPart("idDocumentFile") MultipartFile idDocumentFile,
            @RequestPart(value = "qualityDocsFiles", required = false) List<MultipartFile> qualityDocsFiles) {

        dto.setRegCertificateFile(regCertificateFile);
        dto.setIdDocumentFile(idDocumentFile);
        dto.setQualityDocsFiles(qualityDocsFiles);

        FarmerProfileDto saved = farmerService.createProfile(dto);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/me")
    public ResponseEntity<FarmerProfileDto> getMyProfile() {
        String userId = securityUtils.getCurrentUserId();
        return ResponseEntity.ok(farmerService.getProfileByUserId(userId));
    }

    @PutMapping
    public ResponseEntity<FarmerProfileDto> updateProfile(@RequestBody FarmerProfileDto dto) {
        FarmerProfileDto updated = farmerService.updateProfile(dto);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping(value = "/basic", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FarmerProfileDto> updateBasic(
            @RequestPart("data") FarmerProfileBasicUpdateRequest req,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {

        String userId = securityUtils.getCurrentUserId();

        FarmerProfileDto updated = farmerService.updateBasic(
                userId, req.getFarmName(), req.getDescription(),
                req.getFacebook(), req.getTwitter(), req.getLinkedin(), req.getInstagram(),
                avatar);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/details")
    public ResponseEntity<FarmerProfileDto> updateDetails(@RequestBody FarmerProfileDetailsUpdateRequest req) {
        String userId = securityUtils.getCurrentUserId();
        FarmerProfileDto updated = farmerService.updateDetails(
                userId, req.getYearsOfExperience(), req.getSpecialization(),
                req.getFarmSize(), req.getProductionVolume(), req.getCertification(), req.getWorkingHours());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/address")
    public ResponseEntity<FarmerProfileDto> updateAddress(@RequestBody FarmerProfileAddressUpdateRequest req) {
        String userId = securityUtils.getCurrentUserId();
        FarmerProfileDto updated = farmerService.updateAddress(
                userId, req.getFarmAddress(), req.getIinBin(), req.getBankName(), req.getIbanNumber(),
                req.getLatitude(), req.getLongitude(), req.getCity(), req.getDistrict(), req.getStreet(), req.getHouse());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FarmerProfileDto> updateDocuments(
            @RequestPart(value = "regCertificate", required = false) MultipartFile regCertificate,
            @RequestPart(value = "idDocument", required = false) MultipartFile idDocument,
            @RequestPart(value = "qualityDocs", required = false) List<MultipartFile> qualityDocs) {
        String userId = securityUtils.getCurrentUserId();
        FarmerProfileDto updated = farmerService.updateDocuments(userId, regCertificate, idDocument, qualityDocs);
        return ResponseEntity.ok(updated);
    }

    @PostMapping(value = "/gallery", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FarmerProfileDto> updateGallery(@RequestPart("images") List<MultipartFile> images) {
        String userId = securityUtils.getCurrentUserId();
        FarmerProfileDto updated = farmerService.updateGallery(userId, images);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        farmerService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}

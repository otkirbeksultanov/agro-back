package com.internal.agro.controller;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.service.FarmerService;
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        farmerService.deleteProfile(id);
        return ResponseEntity.noContent().build();
    }
}

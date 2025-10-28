package com.internal.agro.controller;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.mapper.CustomerProfileMapper;
import com.internal.agro.mapper.FarmerProfileMapper;
import com.internal.agro.request.farmer.FarmerProfileAddressUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileBasicUpdateRequest;
import com.internal.agro.request.farmer.FarmerProfileDetailsUpdateRequest;
import com.internal.agro.service.CustomerService;
import com.internal.agro.service.FarmerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/farmer")
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;
    private final FarmerProfileMapper farmerProfileMapper;

    @PostMapping("/create-profile")
    public ResponseEntity<FarmerProfileDto> createProfile() {
        FarmerProfile createdProfile = farmerService.createProfile();
        return ResponseEntity.ok(farmerProfileMapper.toDto(createdProfile));
    }

    @GetMapping("/profile")
    public ResponseEntity<FarmerProfileDto> getProfile() {
        FarmerProfile farmerProfile = farmerService.getFarmerProfile();
        return ResponseEntity.ok(farmerProfileMapper.toDto(farmerProfile));
    }

    @PatchMapping(value = "/basic", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FarmerProfileDto> updateBasic(
            @RequestPart("data") FarmerProfileBasicUpdateRequest dto,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar
    ) {
        FarmerProfile updated = farmerService.updateBasicInfo(dto, avatar);
        return ResponseEntity.ok(farmerProfileMapper.toDto(updated));
    }

    @PatchMapping("/details")
    public ResponseEntity<FarmerProfileDto> updateDetails(@RequestBody FarmerProfileDetailsUpdateRequest dto) {
        FarmerProfile updated = farmerService.updateDetails(dto);
        return ResponseEntity.ok(farmerProfileMapper.toDto(updated));
    }

    @PatchMapping("/address")
    public ResponseEntity<FarmerProfileDto> updateAddress(@RequestBody FarmerProfileAddressUpdateRequest dto) {
        FarmerProfile updated = farmerService.updateAddress(dto);
        return ResponseEntity.ok(farmerProfileMapper.toDto(updated));
    }


}

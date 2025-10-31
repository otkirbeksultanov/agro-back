package com.internal.agro.controller;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.mapper.CustomerProfileMapper;
import com.internal.agro.request.UpdateCustomerProfile;
import com.internal.agro.service.CustomerService;
import com.internal.agro.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerProfileMapper customerProfileMapper;
    private final SecurityUtils securityUtils;

    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileDto> getProfile() {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile profile = customerService
                .getProfileByUserId(userId);

        CustomerProfileDto profileDto = customerProfileMapper.toDto(profile);
        return ResponseEntity.ok(profileDto);
    }

    @PostMapping("/avatar")
    public ResponseEntity<CustomerProfile> updateAvatar(
            @RequestParam("avatar") MultipartFile avatar) {
        return ResponseEntity.ok(customerService.updateAvatar(avatar));
    }

    @PutMapping
    public ResponseEntity<CustomerProfileDto> updateProfile(@Valid @RequestBody UpdateCustomerProfile updateCustomerProfile) {
        return ResponseEntity.ok(customerProfileMapper.toDto(customerService.updateProfile(updateCustomerProfile)));
    }
}

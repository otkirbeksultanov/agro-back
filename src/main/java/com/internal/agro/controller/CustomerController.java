package com.internal.agro.controller;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.mapper.CustomerProfileMapper;
import com.internal.agro.mapper.FarmerProfileMapper;
import com.internal.agro.request.ChangePasswordRequest;
import com.internal.agro.request.UpdateCustomerProfile;
import com.internal.agro.service.CustomerService;
import com.internal.agro.service.FarmerService;
import com.internal.agro.service.implementations.KeycloakAdminService;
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
    private final KeycloakAdminService keycloakAdminService;

    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileDto> getProfile() {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile profile = customerService
                .getProfileByUserId(userId);

        CustomerProfileDto profileDto = customerProfileMapper.toDto(profile);
        return ResponseEntity.ok(profileDto);
    }

    @PostMapping("/avatar")
    public ResponseEntity<CustomerProfileDto> updateAvatar(
            @RequestParam("avatar") MultipartFile avatar) {
        return ResponseEntity.ok(customerService.updateAvatar(avatar));
    }

    @PutMapping
    public ResponseEntity<CustomerProfileDto> updateProfile(@Valid @RequestBody UpdateCustomerProfile updateCustomerProfile) {
        return ResponseEntity.ok(customerProfileMapper.toDto(customerService.updateProfile(updateCustomerProfile)));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest dto) {

        String keycloakUserId = securityUtils.getCurrentUserId();
        String username = securityUtils.getCurrentUsername();

        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return ResponseEntity.badRequest().body("Passwords do not match");
        }

        if (!keycloakAdminService.checkOldPassword(username, dto.getOldPassword())) {
            return ResponseEntity.badRequest().body("Invalid current password");
        }

        keycloakAdminService.changePassword(keycloakUserId, dto.getNewPassword());

        return ResponseEntity.ok("Password changed successfully");
    }
}

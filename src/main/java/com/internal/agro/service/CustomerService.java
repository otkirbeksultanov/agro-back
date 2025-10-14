package com.internal.agro.service;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.request.CustomerProfileUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

public interface CustomerService {
    CustomerProfile getProfileByUserId(String userId);
    void createIfNotExists(String keycloakId, String email);
    CustomerProfile updateProfile(CustomerProfileUpdateRequest profileDetails);
    CustomerProfile updateAvatar(MultipartFile avatar);
}

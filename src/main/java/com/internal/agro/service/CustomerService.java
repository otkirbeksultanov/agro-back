package com.internal.agro.service;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.request.CustomerProfileUpdateRequest;
import com.internal.agro.request.UpdateCustomerProfile;
import org.springframework.web.multipart.MultipartFile;

public interface CustomerService {
    CustomerProfile getProfileByUserId(String userId);
    void createIfNotExists(String keycloakId, String email, String firstName, String lastName);
    CustomerProfile updateProfile(UpdateCustomerProfile updateCustomerProfile);
    CustomerProfileDto updateAvatar(MultipartFile avatar);
}

package com.internal.agro.service.implementations;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.request.CustomerProfileUpdateRequest;
import com.internal.agro.service.CustomerService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerProfileRepository customerRepository;
    private final MinioService minioService;
    private final SecurityUtils securityUtils;

    public CustomerProfile getProfileByUserId(String userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found for user ID: " + userId));
    }

    @Transactional
    public void createIfNotExists(String keycloakId, String email) {
        if (!customerRepository.existsByUserId(keycloakId)) {
            CustomerProfile profile = new CustomerProfile();
            profile.setUserId(keycloakId);
            customerRepository.save(profile);
        }
    }

    @Transactional
    public CustomerProfile updateProfile(CustomerProfileUpdateRequest profileDetails) {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile existingProfile = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found for user ID: " + userId));

        existingProfile.setPhone(profileDetails.getPhone());
        existingProfile.setTown(profileDetails.getTown());
        existingProfile.setProvince(profileDetails.getProvince());
        existingProfile.setAddress(profileDetails.getAddress());

        return customerRepository.save(existingProfile);
    }

    @Transactional
    public CustomerProfile updateAvatar(MultipartFile avatar) {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile existingProfile = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found for user ID: " + userId));

        String avatarUrl = minioService.uploadFile(avatar, "avatars");
        existingProfile.setAvatarUrl(avatarUrl);

        return customerRepository.save(existingProfile);
    }
}

package com.internal.agro.service.implementations;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.request.CustomerProfileUpdateRequest;
import com.internal.agro.request.UpdateCustomerProfile;
import com.internal.agro.service.CustomerService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Slf4j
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

    @Override
    @Transactional
    public void createIfNotExists(String keycloakId, String email, String firstName, String lastName) {
        if (!customerRepository.existsByUserId(keycloakId)) {
            try {
                saveNewProfile(keycloakId, email, firstName, lastName);
            } catch (DataIntegrityViolationException e) {
                log.warn("Profile already created concurrently for user {}", keycloakId);
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveNewProfile(String keycloakId, String email, String firstName, String lastName) {
        CustomerProfile profile = new CustomerProfile();
        profile.setUserId(keycloakId);
        profile.setEmail(email);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setProfileCompleted(false);
        profile.setAvatarUrl("http://localhost:9000/files/avatars/default-avatar.png");
        customerRepository.save(profile);
    }

    @Transactional
    public CustomerProfile updateProfile(UpdateCustomerProfile updateCustomerProfile) {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile existingProfile = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found for user ID: " + userId));

        existingProfile.setFirstName(updateCustomerProfile.getFirstName());
        existingProfile.setLastName(updateCustomerProfile.getLastName());
        existingProfile.setPhone(updateCustomerProfile.getPhone());
        existingProfile.setTown(updateCustomerProfile.getTown());
        existingProfile.setProvince(updateCustomerProfile.getProvince());
        existingProfile.setAddress(updateCustomerProfile.getAddress());
        existingProfile.setProfileCompleted(true);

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

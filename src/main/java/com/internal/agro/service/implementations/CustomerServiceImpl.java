package com.internal.agro.service.implementations;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.mapper.CustomerProfileMapper;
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
    private final CustomerProfileMapper customerProfileMapper;
    private final KeycloakAdminService keycloakAdminService;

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
                keycloakAdminService.addRoleToUser(keycloakId, "CUSTOMER");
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
        profile.setAvatarUrl("https://minio.test.traffic.com.kz/files/avatars/default-avatar.png");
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

        return customerRepository.save(existingProfile);
    }

    @Transactional
    public CustomerProfileDto updateAvatar(MultipartFile avatar) {
        String userId = securityUtils.getCurrentUserId();

        CustomerProfile existingProfile = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found for user ID: " + userId));

        String avatarUrl = minioService.uploadFile(avatar, "avatars");
        existingProfile.setAvatarUrl(avatarUrl);

        customerRepository.save(existingProfile);

        return customerProfileMapper.toDto(existingProfile);
    }
}

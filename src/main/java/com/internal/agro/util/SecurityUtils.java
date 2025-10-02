package com.internal.agro.util;

import com.internal.agro.entity.User;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final FarmerProfileRepository farmerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            throw new AccessDeniedException("Unauthorized");
        }
        return (User) auth.getPrincipal();
    }

    public FarmerProfile getCurrentFarmer() {
        User user = getCurrentUser();
        return farmerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Farmer profile not found for user " + user.getEmail()
                ));
    }

    public CustomerProfile getCurrentCustomer() {
        User user = getCurrentUser();
        return customerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Customer profile not found for user " + user.getEmail()
                ));
    }
}


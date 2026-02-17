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
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final FarmerProfileRepository farmerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Unauthorized");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Jwt jwt) {
            return jwt.getClaimAsString("sub");
        }

        if (principal instanceof OAuth2AuthenticatedPrincipal oAuth2Principal) {
            return oAuth2Principal.getAttribute("sub");
        }

        throw new IllegalStateException("Unsupported principal type: " + principal.getClass());
    }

    public String getCurrentAdminId() {
        return getCurrentUserId();
    }

    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Unauthorized");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Jwt jwt) {
            return jwt.getClaimAsString("preferred_username");
        }

        if (principal instanceof OAuth2AuthenticatedPrincipal p) {
            return p.getAttribute("preferred_username");
        }

        throw new IllegalStateException("Unsupported principal type: " + principal.getClass());
    }

    public FarmerProfile getCurrentFarmer() {
        String userId = getCurrentUserId();
        return farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Farmer profile not found for userId " + userId
                ));
    }

    public CustomerProfile getCurrentCustomer() {
        String userId = getCurrentUserId();
        return customerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Customer profile not found for userId " + userId
                ));
    }

    public String getClaim(String claimName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Unauthorized");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof Jwt jwt) {
            return jwt.getClaimAsString(claimName);
        }

        if (principal instanceof OAuth2AuthenticatedPrincipal oAuth2Principal) {
            return oAuth2Principal.getAttribute(claimName);
        }

        throw new IllegalStateException("Unsupported principal type: " + principal.getClass());
    }
}

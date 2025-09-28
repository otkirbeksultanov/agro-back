package com.internal.agro.service.implementations;

import com.internal.agro.entity.Role;
import com.internal.agro.entity.RoleEnum;
import com.internal.agro.entity.User;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.repository.RoleRepository;
import com.internal.agro.repository.UserRepository;
import com.internal.agro.request.AuthRequest;
import com.internal.agro.request.RegisterRequest;
import com.internal.agro.response.AuthResponse;
import com.internal.agro.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomerProfileRepository customerProfileRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Set<Role> roles = new HashSet<>();

        if (request.getRoles() != null) {
            for (String roleName : request.getRoles()) {
                try {
                    RoleEnum roleEnum = RoleEnum.valueOf(roleName);
                    if (roleEnum != RoleEnum.ROLE_ADMIN) {
                        Role role = roleRepository.findByName(roleEnum)
                                .orElseThrow(() -> new RuntimeException("Role not found: " + roleEnum));
                        roles.add(role);
                    }
                } catch (IllegalArgumentException e) {
                }
            }
        }

        if (roles.isEmpty()) {
            Role defaultRole = roleRepository.findByName(RoleEnum.ROLE_CUSTOMER)
                    .orElseThrow(() -> new RuntimeException("Default role not found"));
            roles.add(defaultRole);
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);

        System.out.println("savedUser class = " + savedUser.getClass().getName());

        if (roles.stream().anyMatch(r -> r.getName() == RoleEnum.ROLE_CUSTOMER)) {
            CustomerProfile profile = CustomerProfile.builder()
                    .user(savedUser)
                    .build();
            customerProfileRepository.save(profile);
        }

        if (roles.stream().anyMatch(r -> r.getName() == RoleEnum.ROLE_FARMER)) {
            FarmerProfile farmerProfile = FarmerProfile.builder()
                    .user(savedUser)
                    .farmName("")
                    .address("")
                    .longitude(0.0)
                    .latitude(0.0)
                    .description("")
                    .build();
            farmerProfileRepository.save(farmerProfile);
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return new AuthResponse(accessToken, refreshToken);
    }
}

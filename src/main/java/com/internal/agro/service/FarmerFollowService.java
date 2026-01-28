package com.internal.agro.service;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerFollow;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FarmerFollowRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FarmerFollowService {

    private final FarmerFollowRepository followRepository;
    private final CustomerProfileRepository customerRepository;
    private final FarmerProfileRepository farmerRepository;

    @Transactional
    public void follow(String userId, Long farmerId) {
        if (followRepository.existsByCustomerUserIdAndFarmerId(userId, farmerId)) {
            return;
        }

        CustomerProfile customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));

        FarmerProfile farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found"));

        FarmerFollow follow = FarmerFollow.builder()
                .customer(customer)
                .farmer(farmer)
                .build();

        followRepository.save(follow);
    }

    @Transactional
    public void unfollow(String userId, Long farmerId) {
        followRepository.findByCustomerUserIdAndFarmerId(userId, farmerId)
                .ifPresent(followRepository::delete);
    }

    public boolean isFollowing(String userId, Long farmerId) {
        return followRepository.existsByCustomerUserIdAndFarmerId(userId, farmerId);
    }

    public long getFollowersCount(Long farmerId) {
        return followRepository.countByFarmerId(farmerId);
    }
}

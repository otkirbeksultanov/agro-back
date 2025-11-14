package com.internal.agro.repository;

import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    List<Campaign> getCampaignsByFarmer(FarmerProfile farmer);
}

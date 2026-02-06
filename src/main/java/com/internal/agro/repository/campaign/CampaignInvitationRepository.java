package com.internal.agro.repository.campaign;

import com.internal.agro.entity.campaign.CampaignInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignInvitationRepository extends JpaRepository<CampaignInvitation, Long> {
    List<CampaignInvitation> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
}

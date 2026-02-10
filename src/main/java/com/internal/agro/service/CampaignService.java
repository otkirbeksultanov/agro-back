package com.internal.agro.service;

import com.internal.agro.entity.campaign.CampaignInvitation;
import com.internal.agro.entity.campaign.CampaignType;
import com.internal.agro.entity.product.Product;
import com.internal.agro.request.CreateCampaignRequest;
import com.internal.agro.response.CampaignResponse;

import java.util.List;

public interface CampaignService {
    CampaignResponse createCampaign(CreateCampaignRequest request);
    CampaignResponse updateCampaign(Long id, CreateCampaignRequest request);
    List<CampaignResponse> getMyCampaigns();
    void deactivateCampaignById(Long id);
    CampaignResponse getCampaignById(Long id);
    CampaignResponse getPublicCampaignById(Long id);
    Double getActiveDiscountForProduct(Product product);
    List<com.internal.agro.response.CampaignInvitationResponse> getMyInvitations();
    void respondToInvitation(Long id, boolean accept);
    void recalculateProductFinalPrice(Product product);
}

package com.internal.agro.service;

import com.internal.agro.entity.Campaign;
import com.internal.agro.entity.product.Product;
import com.internal.agro.request.CreateCampaignRequest;
import com.internal.agro.response.CampaignResponse;

import java.util.List;

public interface CampaignService {
    CampaignResponse createCampaign(CreateCampaignRequest request);
    CampaignResponse updateCampaign(Long id, CreateCampaignRequest request);
    List<CampaignResponse> getMyCampaigns();
    void deleteCampaignById(Long id);
    CampaignResponse getCampaignById(Long id);
    Double getActiveDiscountForProduct(Product product);
}

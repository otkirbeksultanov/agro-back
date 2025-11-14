package com.internal.agro.repository;

import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.campaign.CampaignProduct;
import com.internal.agro.entity.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignProductRepository extends JpaRepository<CampaignProduct, Long> {
    void deleteAllByCampaign(Campaign campaign);
    @Query("SELECT cp.product FROM CampaignProduct cp WHERE cp.campaign = :campaign")
    List<Product> findProductsByCampaign(@Param("campaign") Campaign campaign);
    List<CampaignProduct> findByCampaign(Campaign campaign);
}


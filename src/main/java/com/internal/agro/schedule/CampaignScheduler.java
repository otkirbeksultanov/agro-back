package com.internal.agro.schedule;

import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.product.Product;
import com.internal.agro.repository.CampaignRepository;
import com.internal.agro.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CampaignScheduler {

    private final CampaignRepository campaignRepository;
    private final ProductRepository productRepository;

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void updateCampaignStatuses() {
        LocalDateTime now = LocalDateTime.now();

        List<Campaign> campaigns = campaignRepository.findAll();

        for (Campaign campaign : campaigns) {
            boolean active = !campaign.getStartDate().isAfter(now) && !campaign.getEndDate().isBefore(now);

            if (active && !Boolean.TRUE.equals(campaign.getActive())) {
                activateCampaign(campaign);
            } else if (!active && Boolean.TRUE.equals(campaign.getActive())) {
                deactivateCampaign(campaign);
            }
        }
    }

    private void activateCampaign(Campaign campaign) {
        campaign.setActive(true);
        List<Product> products = campaign.getProducts();
        products.forEach(p -> {
            double discounted = p.getPrice() * (1 - campaign.getDiscountPercent() / 100);
            p.setFinalPrice(Math.round(discounted * 100.0) / 100.0);
        });
        productRepository.saveAll(products);
        campaignRepository.save(campaign);
    }

    private void deactivateCampaign(Campaign campaign) {
        campaign.setActive(false);
        List<Product> products = campaign.getProducts();
        products.forEach(p -> p.setFinalPrice(p.getPrice()));
        productRepository.saveAll(products);
        campaignRepository.save(campaign);
    }
}


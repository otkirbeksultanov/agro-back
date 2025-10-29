package com.internal.agro.service.implementations;

import com.internal.agro.entity.Campaign;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.exception.ResourceNotFoundException;
import com.internal.agro.mapper.CampaignMapper;
import com.internal.agro.repository.CampaignRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.CreateCampaignRequest;
import com.internal.agro.response.CampaignResponse;
import com.internal.agro.response.ProductResponse;
import com.internal.agro.service.CampaignService;
import com.internal.agro.util.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {

    private final SecurityUtils securityUtils;
    private final ProductRepository productRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignMapper campaignMapper;

    @Override
    public CampaignResponse getCampaignById(Long id) {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Акция не найдена"));

        if (!campaign.getFarmer().getId().equals(farmerProfile.getId())) {
            throw new SecurityException("Вы не можете просматривать чужую акцию");
        }

        return campaignMapper.toResponse(campaign);
    }

    @Override
    public List<CampaignResponse> getMyCampaigns() {
        FarmerProfile farmerProfile = securityUtils.getCurrentFarmer();
        List<Campaign> campaign = campaignRepository.getCampaignsByFarmer(farmerProfile);
        return campaignMapper.toResponseList(campaign);
    }

    @Override
    public CampaignResponse createCampaign(CreateCampaignRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Дата начала не может быть позже даты окончания");
        }

        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        List<Product> products = productRepository.findAllById(request.getProductIds());

        for (Product product : products) {
            if (!product.getFarmer().getUserId().equals(farmer.getUserId())) {
                throw new SecurityException("Вы не можете добавить скидку к чужому товару: " + product.getTitle());
            }
        }

        Campaign campaign = Campaign.builder()
                .name(request.getName())
                .discountPercent(request.getDiscountPercent())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isActive(true)
                .farmer(farmer)
                .products(products)
                .build();

        campaignRepository.save(campaign);

        LocalDateTime now = LocalDateTime.now();
        products.forEach(product -> {
            if (!request.getStartDate().isAfter(now) && !request.getEndDate().isBefore(now)) {
                double discounted = product.getPrice() * (1 - request.getDiscountPercent() / 100);
                product.setFinalPrice(Math.round(discounted * 100.0) / 100.0);
            } else {
                product.setFinalPrice(product.getPrice());
            }
        });

        productRepository.saveAll(products);

        return campaignMapper.toResponse(campaign);
    }

    @Override
    @Transactional
    public CampaignResponse updateCampaign(Long id, CreateCampaignRequest request) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Акция не найдена"));

        if (!campaign.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("Вы не можете изменять чужую акцию");
        }

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Дата начала не может быть позже даты окончания");
        }

        List<Product> oldProducts = new ArrayList<>(campaign.getProducts());
        List<Product> newProducts = productRepository.findAllById(request.getProductIds());
        List<Product> removedProducts = oldProducts.stream()
                .filter(old -> newProducts.stream().noneMatch(n -> n.getId().equals(old.getId())))
                .toList();

        campaign.setName(request.getName());
        campaign.setDiscountPercent(request.getDiscountPercent());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setProducts(newProducts);

        LocalDateTime now = LocalDateTime.now();

        newProducts.forEach(product -> {
            if (!request.getStartDate().isAfter(now) && !request.getEndDate().isBefore(now)) {
                double discounted = product.getPrice() * (1 - request.getDiscountPercent() / 100);
                product.setFinalPrice(Math.round(discounted * 100.0) / 100.0);
            } else {
                product.setFinalPrice(product.getPrice());
            }
        });

        removedProducts.forEach(product -> product.setFinalPrice(product.getPrice()));

        productRepository.saveAll(newProducts);
        productRepository.saveAll(removedProducts);
        campaignRepository.save(campaign);

        return campaignMapper.toResponse(campaign);
    }

    @Override
    @Transactional
    public void deleteCampaignById(Long id) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Кампания не найдена"));

        if (!campaign.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("Вы не можете удалить чужую акцию");
        }

        List<Product> products = campaign.getProducts();
        for (Product product : products) {
            product.setFinalPrice(product.getPrice());
        }
        productRepository.saveAll(products);

        campaign.getProducts().clear();
        campaignRepository.save(campaign);
        campaignRepository.delete(campaign);
        campaignRepository.flush();
    }

    @Override
    public Double getActiveDiscountForProduct(Product product) {
        LocalDateTime now = LocalDateTime.now();

        return product.getCampaigns().stream()
                .filter(Campaign::getIsActive)
                .filter(c -> !c.getStartDate().isAfter(now) && !c.getEndDate().isBefore(now))
                .map(Campaign::getDiscountPercent)
                .max(Double::compareTo)
                .orElse(0.0);
    }
}

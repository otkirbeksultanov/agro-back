package com.internal.agro.service.implementations;

import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.campaign.CampaignProduct;
import com.internal.agro.entity.campaign.CampaignType;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import com.internal.agro.exception.ResourceNotFoundException;
import com.internal.agro.mapper.CampaignMapper;
import com.internal.agro.repository.CampaignProductRepository;
import com.internal.agro.repository.CampaignRepository;
import com.internal.agro.repository.ProductRepository;
import com.internal.agro.request.CreateCampaignRequest;
import com.internal.agro.response.CampaignResponse;
import com.internal.agro.service.CampaignService;
import com.internal.agro.util.SecurityUtils;
import com.internal.agro.entity.campaign.CampaignInvitation;
import com.internal.agro.repository.campaign.CampaignInvitationRepository;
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
    private final CampaignProductRepository campaignProductRepository;
    private final CampaignInvitationRepository invitationRepository;
    private final CampaignMapper campaignMapper;

    // ======================
    // Получение кампаний
    // ======================

    @Override
    public CampaignResponse getCampaignById(Long id) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Акция не найдена"));

        if (!campaign.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("Вы не можете просматривать чужую акцию");
        }

        return campaignMapper.toResponse(campaign);
    }

    @Override
    public CampaignResponse getPublicCampaignById(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .filter(Campaign::getActive)
                .orElseThrow(() -> new EntityNotFoundException("Акция не найдена или завершена"));
        
        return campaignMapper.toResponse(campaign);
    }

    @Override
    public List<CampaignResponse> getMyCampaigns() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        List<Campaign> campaigns = campaignRepository.getCampaignsByFarmer(farmer);

        return campaignMapper.toResponseList(campaigns);
    }

    // ======================
    // Создание кампаний
    // ======================

    @Transactional
    @Override
    public CampaignResponse createCampaign(CreateCampaignRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Дата начала не может быть позже даты окончания");
        }

        CampaignType type = request.getType();
        FarmerProfile farmer = null;

        if (type == CampaignType.SELLER) {
            farmer = securityUtils.getCurrentFarmer();
        }

        List<Product> products = productRepository.findAllById(request.getProductIds());

        if (type == CampaignType.SELLER && farmer != null) {
            for (Product product : products) {
                if (!product.getFarmer().getUserId().equals(farmer.getUserId())) {
                    throw new SecurityException("Вы не можете добавить скидку к чужому товару: " + product.getTitle());
                }
            }
        }

        Campaign campaign = Campaign.builder()
                .name(request.getName())
                .discountPercent(request.getDiscountPercent())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .active(true)
                .farmer(farmer)
                .type(type)
                .build();

        campaignRepository.save(campaign);

        for (Product product : products) {
            CampaignProduct cp = new CampaignProduct();
            cp.setCampaign(campaign);
            cp.setProduct(product);
            if (type == CampaignType.SELLER) {
                cp.setSellerDiscount(request.getDiscountPercent());
                cp.setApproved(true);
            } else {
                cp.setMarketplaceDiscount(request.getDiscountPercent());
                cp.setApproved(false);
            }
            campaignProductRepository.save(cp);
        }

        if (type == CampaignType.SELLER) {
            recalculateProductsFinalPrice(products);
        }
        return campaignMapper.toResponse(campaign);
    }

    // ======================
    // Обновление кампании
    // ======================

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

        campaign.setName(request.getName());
        campaign.setDiscountPercent(request.getDiscountPercent());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaignRepository.save(campaign);

        campaignProductRepository.deleteAllByCampaign(campaign);

        List<Product> newProducts = productRepository.findAllById(request.getProductIds());
        newProducts.forEach(product ->
                product.getCampaignProducts().removeIf(cp ->
                        cp.getCampaign().getId().equals(campaign.getId()))
        );

        for (Product product : newProducts) {
            CampaignProduct cp = new CampaignProduct();
            cp.setCampaign(campaign);
            cp.setProduct(product);

            if (campaign.getType() == CampaignType.SELLER) {
                cp.setSellerDiscount(request.getDiscountPercent());
            } else {
                cp.setMarketplaceDiscount(request.getDiscountPercent());
            }

            cp.setApproved(true);
            campaignProductRepository.save(cp);

            product.getCampaignProducts().add(cp);
        }

        recalculateProductsFinalPrice(newProducts);

        return campaignMapper.toResponse(campaign);
    }

    // ======================
    // Удаление кампании
    // ======================

    @Override
    @Transactional
    public void deactivateCampaignById(Long id) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Кампания не найдена"));

        if (!campaign.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("Вы не можете деактивировать чужую акцию");
        }

        campaign.setActive(false);
        campaignRepository.save(campaign);

        List<CampaignProduct> campaignProducts = campaignProductRepository.findByCampaign(campaign);
        campaignProducts.forEach(cp -> cp.setApproved(false));
        campaignProductRepository.saveAll(campaignProducts);

        List<Product> products = campaignProducts.stream()
                .map(CampaignProduct::getProduct)
                .distinct()
                .toList();

        products.forEach(p -> p.setFinalPrice(p.getPrice()));
        productRepository.saveAll(products);
    }

    // ======================
    // Подсчёт скидки и авто-деактивация
    // ======================

    private void recalculateProductsFinalPrice(List<Product> products) {
        products.forEach(this::recalculateProductFinalPrice);
        productRepository.saveAll(products);
    }

    @Override
    public void recalculateProductFinalPrice(Product product) {
        double basePrice = product.getPrice();
        double totalDiscount = 0.0;
        LocalDateTime now = LocalDateTime.now();

        List<CampaignProduct> activeCampaignProducts = product.getCampaignProducts().stream()
                .filter(cp -> {
                    Campaign c = cp.getCampaign();
                    boolean activeNow = c.getActive()
                            && Boolean.TRUE.equals(cp.getApproved())
                            && !c.getStartDate().isAfter(now)
                            && !c.getEndDate().isBefore(now);

                    if (!activeNow && c.getActive()) {
                        c.setActive(false);
                        campaignRepository.save(c);
                    }

                    return activeNow;
                })
                .toList();

        for (CampaignProduct cp : activeCampaignProducts) {
            if (cp.getSellerDiscount() != null)
                totalDiscount += cp.getSellerDiscount();
            if (cp.getMarketplaceDiscount() != null)
                totalDiscount += cp.getMarketplaceDiscount();
        }

        if (totalDiscount > 100) {
            totalDiscount = 100;
        }

        double finalPrice = basePrice * (1 - totalDiscount / 100.0);
        product.setFinalPrice(Math.round(finalPrice * 100.0) / 100.0);
    }

    // ======================
    // Вспомогательные методы
    // ======================

    @Override
    public List<com.internal.agro.response.CampaignInvitationResponse> getMyInvitations() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        List<CampaignInvitation> invitations = invitationRepository.findByFarmerIdOrderByCreatedAtDesc(farmer.getId());
        return campaignMapper.toInvitationResponseList(invitations);
    }

    @Override
    @Transactional
    public void respondToInvitation(Long id, boolean accept) {
        CampaignInvitation invitation = invitationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Приглашение не найдено"));

        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        if (!invitation.getFarmer().getId().equals(farmer.getId())) {
            throw new SecurityException("Это приглашение не для вас");
        }

        invitation.setStatus(accept ? CampaignInvitation.InvitationStatus.ACCEPTED : CampaignInvitation.InvitationStatus.REJECTED);
        invitation.setRespondedAt(LocalDateTime.now());
        invitationRepository.save(invitation);

        if (accept) {
            List<CampaignProduct> cps = campaignProductRepository.findByCampaign(invitation.getCampaign());
            List<Product> productsToRecalculate = new ArrayList<>();
            for (CampaignProduct cp : cps) {
                if (cp.getProduct().getFarmer().getId().equals(farmer.getId())) {
                    cp.setApproved(true);
                    productsToRecalculate.add(cp.getProduct());
                }
            }
            campaignProductRepository.saveAll(cps);
            recalculateProductsFinalPrice(productsToRecalculate);
        }
    }

    @Override
    public Double getActiveDiscountForProduct(Product product) {
        LocalDateTime now = LocalDateTime.now();

        return product.getCampaignProducts().stream()
                .filter(cp -> {
                    Campaign c = cp.getCampaign();
                    return c.getActive() &&
                            !c.getStartDate().isAfter(now) &&
                            !c.getEndDate().isBefore(now);
                })
                .map(cp -> {
                    double discount = 0.0;
                    if (cp.getSellerDiscount() != null) discount += cp.getSellerDiscount();
                    if (cp.getMarketplaceDiscount() != null) discount += cp.getMarketplaceDiscount();
                    return discount;
                })
                .max(Double::compareTo)
                .orElse(0.0);
    }
}

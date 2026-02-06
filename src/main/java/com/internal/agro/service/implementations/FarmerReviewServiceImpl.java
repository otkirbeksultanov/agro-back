package com.internal.agro.service.implementations;

import com.internal.agro.dto.SimpleCustomerDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.ProductImage;
import com.internal.agro.entity.product.ProductRating;
import com.internal.agro.entity.product.ProductRatingImage;
import com.internal.agro.exception.ResourceNotFoundException;
import com.internal.agro.repository.ProductRatingRepository;
import com.internal.agro.response.FarmerReviewResponse;
import com.internal.agro.response.FarmerReviewStatsResponse;
import com.internal.agro.service.FarmerReviewService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FarmerReviewServiceImpl implements FarmerReviewService {
    
    private final ProductRatingRepository productRatingRepository;
    private final SecurityUtils securityUtils;
    
    @Override
    @Transactional(readOnly = true)
    public FarmerReviewStatsResponse getReviewStats() {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        Long totalReviews = productRatingRepository.countByProduct_Farmer_Id(farmer.getId());
        Double averageRating = productRatingRepository.getAverageRatingByFarmerId(farmer.getId());
        Long unansweredCount = productRatingRepository.countUnansweredByFarmer(farmer);
        Long answeredCount = totalReviews - unansweredCount;
        
        // Rating distribution
        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            Page<ProductRating> page = productRatingRepository.findByFarmerAndRating(farmer, i, PageRequest.of(0, 1));
            ratingDistribution.put(i, page.getTotalElements());
        }
        
        return FarmerReviewStatsResponse.builder()
                .totalReviews(totalReviews)
                .averageRating(averageRating != null ? averageRating : 0.0)
                .unansweredCount(unansweredCount)
                .answeredCount(answeredCount)
                .ratingDistribution(ratingDistribution)
                .recentReviewsCount(0L) // Can be calculated if needed
                .build();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FarmerReviewResponse> getReviews(int page, int size, String filter, Integer rating) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<ProductRating> reviews;
        
        if (rating != null && rating >= 1 && rating <= 5) {
            reviews = productRatingRepository.findByFarmerAndRating(farmer, rating, pageRequest);
        } else if ("unanswered".equals(filter)) {
            reviews = productRatingRepository.findUnansweredByFarmer(farmer, pageRequest);
        } else if ("answered".equals(filter)) {
            reviews = productRatingRepository.findAnsweredByFarmer(farmer, pageRequest);
        } else {
            reviews = productRatingRepository.findByProduct_Farmer(farmer, pageRequest);
        }
        
        return reviews.map(this::toResponse);
    }
    
    @Override
    @Transactional
    public FarmerReviewResponse replyToReview(Long reviewId, String reply) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        ProductRating rating = productRatingRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден"));
        
        // Verify this review belongs to farmer's product
        if (!rating.getProduct().getFarmer().getId().equals(farmer.getId())) {
            throw new ResourceNotFoundException("Отзыв не найден");
        }
        
        rating.setFarmerReply(reply);
        rating.setFarmerReplyAt(LocalDateTime.now());
        
        ProductRating saved = productRatingRepository.save(rating);
        return toResponse(saved);
    }
    
    @Override
    @Transactional
    public void deleteReply(Long reviewId) {
        FarmerProfile farmer = securityUtils.getCurrentFarmer();
        
        ProductRating rating = productRatingRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Отзыв не найден"));
        
        if (!rating.getProduct().getFarmer().getId().equals(farmer.getId())) {
            throw new ResourceNotFoundException("Отзыв не найден");
        }
        
        rating.setFarmerReply(null);
        rating.setFarmerReplyAt(null);
        productRatingRepository.save(rating);
    }
    
    private FarmerReviewResponse toResponse(ProductRating rating) {
        String productImage = null;
        if (rating.getProduct().getImages() != null && !rating.getProduct().getImages().isEmpty()) {
            productImage = rating.getProduct().getImages().stream()
                    .filter(ProductImage::getIsPrimary)
                    .findFirst()
                    .map(ProductImage::getUrl)
                    .orElse(rating.getProduct().getImages().get(0).getUrl());
        }
        
        List<String> reviewImages = rating.getImages() != null 
                ? rating.getImages().stream().map(ProductRatingImage::getImageUrl).toList() 
                : List.of();
        
        SimpleCustomerDto customer = SimpleCustomerDto.builder()
                .firstName(rating.getCustomer().getFirstName())
                .lastName(rating.getCustomer().getLastName())
                .avatarUrl(rating.getCustomer().getAvatarUrl())
                .build();
        
        return FarmerReviewResponse.builder()
                .id(rating.getId())
                .rating(rating.getRating())
                .comment(rating.getComment())
                .images(reviewImages)
                .customer(customer)
                .createdAt(rating.getCreatedAt())
                .farmerReply(rating.getFarmerReply())
                .farmerReplyAt(rating.getFarmerReplyAt())
                .productId(rating.getProduct().getId())
                .productTitle(rating.getProduct().getTitle())
                .productImage(productImage)
                .productSlug(rating.getProduct().getSlug())
                .build();
    }
}

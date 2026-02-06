package com.internal.agro.service;

import com.internal.agro.response.FarmerReviewResponse;
import com.internal.agro.response.FarmerReviewStatsResponse;
import org.springframework.data.domain.Page;

public interface FarmerReviewService {
    
    FarmerReviewStatsResponse getReviewStats();
    
    Page<FarmerReviewResponse> getReviews(int page, int size, String filter, Integer rating);
    
    FarmerReviewResponse replyToReview(Long reviewId, String reply);
    
    void deleteReply(Long reviewId);
}

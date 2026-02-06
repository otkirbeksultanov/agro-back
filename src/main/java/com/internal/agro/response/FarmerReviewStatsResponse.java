package com.internal.agro.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FarmerReviewStatsResponse {
    private Long totalReviews;
    private Double averageRating;
    private Long unansweredCount;
    private Long answeredCount;
    private Map<Integer, Long> ratingDistribution; // 1-5 stars count
    private Long recentReviewsCount; // last 7 days
}

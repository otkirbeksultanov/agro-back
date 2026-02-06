package com.internal.agro.controller;

import com.internal.agro.request.FarmerReplyRequest;
import com.internal.agro.response.FarmerReviewResponse;
import com.internal.agro.response.FarmerReviewStatsResponse;
import com.internal.agro.service.FarmerReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farmer/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('FARMER')")
public class FarmerReviewController {
    
    private final FarmerReviewService farmerReviewService;
    
    @GetMapping("/stats")
    public ResponseEntity<FarmerReviewStatsResponse> getReviewStats() {
        return ResponseEntity.ok(farmerReviewService.getReviewStats());
    }
    
    @GetMapping
    public ResponseEntity<Page<FarmerReviewResponse>> getReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) Integer rating) {
        return ResponseEntity.ok(farmerReviewService.getReviews(page, size, filter, rating));
    }
    
    @PostMapping("/{reviewId}/reply")
    public ResponseEntity<FarmerReviewResponse> replyToReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody FarmerReplyRequest request) {
        return ResponseEntity.ok(farmerReviewService.replyToReview(reviewId, request.getReply()));
    }
    
    @DeleteMapping("/{reviewId}/reply")
    public ResponseEntity<Void> deleteReply(@PathVariable Long reviewId) {
        farmerReviewService.deleteReply(reviewId);
        return ResponseEntity.noContent().build();
    }
}

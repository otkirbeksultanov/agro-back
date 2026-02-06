package com.internal.agro.response;

import com.internal.agro.dto.SimpleCustomerDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FarmerReviewResponse {
    private Long id;
    private Integer rating;
    private String comment;
    private List<String> images;
    private SimpleCustomerDto customer;
    private LocalDateTime createdAt;
    private String farmerReply;
    private LocalDateTime farmerReplyAt;
    
    // Product info
    private Long productId;
    private String productTitle;
    private String productImage;
    private String productSlug;
}

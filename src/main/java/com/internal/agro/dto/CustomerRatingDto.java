package com.internal.agro.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CustomerRatingDto {
    private Long id;
    private Integer rating;
    private String comment;
    private List<String> images;
    private LocalDateTime createdAt;
    private CustomerRatingProductDto productDto;
    private String farmerReply;
    private LocalDateTime farmerReplyAt;
}


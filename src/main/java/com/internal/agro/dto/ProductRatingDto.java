package com.internal.agro.dto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductRatingDto {
    private Long id;
    private Integer rating;
    private String comment;
    private List<String> images;
    private SimpleCustomerDto customer;
    private LocalDateTime createdAt;
    private String farmerReply;
    private LocalDateTime farmerReplyAt;
}


package com.internal.agro.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscountInfo {
    private Double discountPercent;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

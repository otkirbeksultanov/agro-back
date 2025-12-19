package com.internal.agro.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StatisticsRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String periodType;
    private boolean compareWithPrevious;
    private Long farmerId;
}

package com.internal.agro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SimpleCustomerDto {
    private String firstName;
    private String lastName;
    private String avatarUrl;
}


package com.internal.agro.dto;

import java.util.List;

public record CustomerProfileDto(
        Long id,
        String userId,
        String firstName,
        String lastName,
        String phone,
        String town,
        String province,
        String avatarUrl,
        List<AddressDto> addresses) {
}

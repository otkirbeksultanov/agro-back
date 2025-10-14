package com.internal.agro.dto;

import java.util.List;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        List<String> roles
) {}

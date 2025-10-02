package com.internal.agro.dto;

import java.util.Set;

public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        Set<String> roles
) {}

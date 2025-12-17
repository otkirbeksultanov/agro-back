package com.internal.agro.dto;

public record CustomerInfoDto(Long id,
                              String firstName,
                              String lastName,
                              String phone,
                              String avatarUrl) {
}

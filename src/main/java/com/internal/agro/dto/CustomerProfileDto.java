package com.internal.agro.dto;

public record CustomerProfileDto(Long id, String userId, String phone, String town, String province, String address, String avatarUrl) {
}

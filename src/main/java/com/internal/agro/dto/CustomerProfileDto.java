package com.internal.agro.dto;

public record CustomerProfileDto(Long id, String userId, String firstName, String lastName, String phone, String town, String province, String address, String avatarUrl) {
}

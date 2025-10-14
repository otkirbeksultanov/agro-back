package com.internal.agro.mapper;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CustomerProfileMapper {

    CustomerProfileMapper INSTANCE = Mappers.getMapper(CustomerProfileMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "town", source = "town")
    @Mapping(target = "province", source = "province")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    CustomerProfileDto toDto(CustomerProfile entity);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "town", source = "town")
    @Mapping(target = "province", source = "province")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    CustomerProfile toEntity(CustomerProfileDto dto);
}

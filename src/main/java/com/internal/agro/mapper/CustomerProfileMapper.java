package com.internal.agro.mapper;

import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.entity.customer.CustomerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = AddressMapper.class)
public interface CustomerProfileMapper {

    CustomerProfileMapper INSTANCE = Mappers.getMapper(CustomerProfileMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "town", source = "town")
    @Mapping(target = "province", source = "province")
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    @Mapping(target = "addresses", source = "addresses")
    CustomerProfileDto toDto(CustomerProfile entity);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "town", source = "town")
    @Mapping(target = "province", source = "province")
    @Mapping(target = "avatarUrl", source = "avatarUrl")
    @Mapping(target = "addresses", ignore = true)
    CustomerProfile toEntity(CustomerProfileDto dto);
}

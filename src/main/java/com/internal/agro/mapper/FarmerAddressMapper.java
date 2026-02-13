package com.internal.agro.mapper;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.entity.farmer.FarmerAddress;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FarmerAddressMapper {

    AddressDto toDto(FarmerAddress entity);
    List<AddressDto> toDto(List<FarmerAddress> entities);

    @Mapping(target = "farmerProfile", ignore = true)
    FarmerAddress fromDto(AddressDto dto);

    List<FarmerAddress> fromDto(List<AddressDto> dtos);
}

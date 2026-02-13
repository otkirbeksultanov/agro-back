package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerInfoDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {FarmerAddressMapper.class})
public interface FarmerInfoDtoMapper {

    @Mapping(target = "address", source = "address")
    FarmerInfoDto toDto(FarmerProfile entity);
}

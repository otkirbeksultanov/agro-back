package com.internal.agro.mapper;

import com.internal.agro.dto.FarmerProfileDto;
import com.internal.agro.entity.farmer.FarmerProfile;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface FarmerProfileMapper {

    FarmerProfileMapper INSTANCE = Mappers.getMapper(FarmerProfileMapper.class);

    FarmerProfileDto toDto(FarmerProfile entity);

    FarmerProfile toEntity(FarmerProfileDto dto);
}

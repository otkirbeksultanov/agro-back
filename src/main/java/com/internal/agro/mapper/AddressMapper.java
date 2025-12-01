package com.internal.agro.mapper;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.entity.customer.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    AddressDto toDto(Address entity);
    List<AddressDto> toDto(List<Address> entities);

    @Mapping(target = "customerProfile", ignore = true)
    Address fromDto(AddressDto dto);

    List<Address> fromDto(List<AddressDto> dtos);
}

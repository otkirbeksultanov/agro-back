package com.internal.agro.mapper;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.entity.customer.Address;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressDto toDto(Address entity);
    Address toEntity(AddressDto dto);
}

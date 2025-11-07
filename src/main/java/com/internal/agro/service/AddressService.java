package com.internal.agro.service;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.entity.customer.Address;

import java.util.List;

public interface AddressService {
    List<AddressDto> getMyAddresses();
    AddressDto addAddress(AddressDto addressDto);
    List<AddressDto> selectAddress(Long id);
}

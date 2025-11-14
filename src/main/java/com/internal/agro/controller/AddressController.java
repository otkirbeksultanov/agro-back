package com.internal.agro.controller;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/addresses")
public class AddressController {

    private final AddressService addressService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public List<AddressDto> getMyAddresses() {
        return addressService.getMyAddresses();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping
    public AddressDto createAddress(@RequestBody AddressDto addressDto) {
        return addressService.addAddress(addressDto);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping("/{id}/select")
    public List<AddressDto> selectAddress(@PathVariable Long id) {
        return addressService.selectAddress(id);
    }
}

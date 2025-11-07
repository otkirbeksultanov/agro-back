package com.internal.agro.service.implementations;

import com.internal.agro.dto.AddressDto;
import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.mapper.AddressMapper;
import com.internal.agro.repository.AddressRepository;
import com.internal.agro.service.AddressService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final SecurityUtils securityUtils;
    private final AddressMapper addressMapper;

    @Override
    public List<AddressDto> getMyAddresses(){
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();
        return addressMapper.toDto(addressRepository.findAllByCustomerProfile(customerProfile));
    }

    @Override
    public AddressDto addAddress(AddressDto addressDto) {
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();

        Address address = addressMapper.fromDto(addressDto);
        address.setCustomerProfile(customerProfile);

        return addressMapper.toDto(addressRepository.save(address));
    }

    @Override
    @Transactional
    public List<AddressDto> selectAddress(Long id) {
        CustomerProfile customerProfile = securityUtils.getCurrentCustomer();
        List<Address> addresses = addressRepository.findAllByCustomerProfile(customerProfile);

        addresses.forEach(a -> a.setDefault(false));

        Address selected = addresses.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Address not found"));

        selected.setDefault(true);
        addressRepository.saveAll(addresses);
        return addressMapper.toDto(addresses);
    }
}

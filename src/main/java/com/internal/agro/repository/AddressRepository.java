package com.internal.agro.repository;

import com.internal.agro.entity.customer.Address;
import com.internal.agro.entity.customer.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findAllByCustomerProfile(CustomerProfile customerProfile);
}

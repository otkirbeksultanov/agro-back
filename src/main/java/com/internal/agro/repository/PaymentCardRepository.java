package com.internal.agro.repository;

import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.customer.PaymentCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentCardRepository extends JpaRepository<PaymentCard, Long> {
    List<PaymentCard> findByCustomerProfile(CustomerProfile customerProfile);
    List<PaymentCard> findByCustomerProfileOrderByIsDefaultDesc(CustomerProfile customerProfile);
}

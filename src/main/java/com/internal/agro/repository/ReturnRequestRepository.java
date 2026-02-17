package com.internal.agro.repository;

import com.internal.agro.entity.order.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {
    List<ReturnRequest> findAllByCustomerProfileId(Long customerProfileId);
    List<ReturnRequest> findAllByOrderId(Long orderId);
}

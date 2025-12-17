package com.internal.agro.repository;

import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.order.SubOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubOrderRepository extends JpaRepository<SubOrder, Long> {
    List<SubOrder> findAllByFarmer(FarmerProfile farmer);
}

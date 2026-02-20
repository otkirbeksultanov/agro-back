package com.internal.agro.response.order;

import com.internal.agro.dto.CustomerInfoDto;
import com.internal.agro.dto.CustomerProfileDto;
import com.internal.agro.dto.FarmerInfoDto;
import com.internal.agro.entity.product.DeliveryType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SubOrderResponse {
    private Long id;
    private Long orderId;
    private FarmerInfoDto farmer;
    private String status;
    private Double totalAmount;
    private DeliveryType deliveryType;
    private CustomerInfoDto customer;
    private Double deliveryPrice;
    private Boolean isHubDelivery;
    private String paymentMethod;
    private List<OrderItemResponse> items;
    private LocalDateTime orderCreatedAt;
}

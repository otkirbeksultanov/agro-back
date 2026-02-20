package com.internal.agro.request.order;

import com.internal.agro.entity.order.PaymentMethod;
import com.internal.agro.entity.product.DeliveryType;
import lombok.Data;

import java.util.Map;

@Data
public class OrderRequest {
    private Long addressId;
    private String comment;
    private PaymentMethod paymentMethod;
    private Map<Long, DeliveryType> deliverySelections;
}

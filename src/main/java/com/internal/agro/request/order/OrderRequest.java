package com.internal.agro.request.order;

import com.internal.agro.entity.order.PaymentMethod;
import lombok.Data;

@Data
public class OrderRequest {
    private Long addressId;
    private String comment;
    private PaymentMethod paymentMethod;
}

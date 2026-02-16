package com.internal.agro.response.order;

import com.internal.agro.entity.product.UnitType;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class OrderItemResponse {
    private Long id;
    private Long productId;
    private String productTitle;
    private String productImage;
    private Long farmerId;
    private String farmerName;
    private Integer quantity;
    private UnitType unitType;
    private Double priceAtOrder;
    private Double subtotal;
    private Boolean isPreorder;
    private LocalDate estimatedDelivery;
}

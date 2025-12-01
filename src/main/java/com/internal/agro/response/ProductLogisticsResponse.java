package com.internal.agro.response;

import com.internal.agro.entity.product.DeliveryType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLogisticsResponse {

    private Boolean isPerishable;

    private Integer shelfLife;

    private Integer storageTemperature;

    private DeliveryType deliveryType;
}

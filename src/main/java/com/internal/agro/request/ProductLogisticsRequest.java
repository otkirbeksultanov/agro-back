package com.internal.agro.request;

import com.internal.agro.entity.product.DeliveryType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLogisticsRequest {

    private Boolean isPerishable = false;

    @Min(value = 1, message = "Shelf life must be at least 1 day")
    private Integer shelfLife;

    @Min(value = -50, message = "Storage temperature seems unrealistic")
    @Max(value = 50, message = "Storage temperature seems unrealistic")
    private Integer storageTemperature;

    private Set<DeliveryType> deliveryTypes;
}



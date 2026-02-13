package com.internal.agro.response;


import com.internal.agro.dto.FarmerInfoDto;
import com.internal.agro.entity.product.UnitType;
import lombok.Data;

@Data
public class CartItemResponse {
    private Long id;
    private Long productId;
    private String productSlug;
    private String productTitle;
    private String productImage;
    private Double priceAtAddition;
    private Double basePrice;
    private Double discountPercent;
    private UnitType unit;
    private Integer quantity;
    private Double subtotal;
    private Integer availableQuantity;
    private Boolean outOfStock;

    private FarmerInfoDto farmerInfo;
    private ProductLogisticsResponse logistics;
}

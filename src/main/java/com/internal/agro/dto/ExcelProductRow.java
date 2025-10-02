package com.internal.agro.dto;

import com.internal.agro.entity.product.UnitType;
import lombok.*;

import java.util.List;

@Data
public class ExcelProductRow {
    private String title;
    private String description;
    private Double price;
    private Integer stockQuantity;
    private UnitType unit;
    private String sku;
    private String barcode;
    private Integer minOrderQuantity;
    private List<Long> categoryIds;
}


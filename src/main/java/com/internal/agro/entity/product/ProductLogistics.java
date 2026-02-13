package com.internal.agro.entity.product;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLogistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private Boolean isPerishable;
    private Integer shelfLife;
    private Integer storageTemperature;

    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    private Double weightKg;
    private Double volumeM3;
    private Boolean requiresRefrigeration;
}

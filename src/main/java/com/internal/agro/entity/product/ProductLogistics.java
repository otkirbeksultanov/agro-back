package com.internal.agro.entity.product;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_logistics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductLogistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Boolean isPerishable = false;
    private Integer shelfLife;
    private Integer storageTemperature;

    @Enumerated(EnumType.STRING)
    private DeliveryType deliveryType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}

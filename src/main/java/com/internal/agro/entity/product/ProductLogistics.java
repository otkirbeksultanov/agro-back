package com.internal.agro.entity.product;

import jakarta.persistence.*;
import lombok.*;

import java.util.EnumSet;
import java.util.Set;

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

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "product_delivery_types", joinColumns = @JoinColumn(name = "product_logistics_id"))
    @Column(name = "delivery_type")
    @Builder.Default
    private Set<DeliveryType> deliveryTypes = EnumSet.noneOf(DeliveryType.class);

    private Double weightKg;
    private Double volumeM3;
    private Boolean requiresRefrigeration;
}

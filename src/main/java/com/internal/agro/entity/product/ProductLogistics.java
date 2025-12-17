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

    @OneToOne
    private Product product;

    private Boolean perishable;
    private Double weightKg;
    private Double volumeM3;
    private Boolean allowIntercity;
    private Boolean requiresRefrigeration;
}

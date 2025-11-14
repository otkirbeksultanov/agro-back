package com.internal.agro.entity.campaign;

import com.internal.agro.entity.product.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "campaign_products")
@Getter
@Setter
public class CampaignProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Campaign campaign;

    @ManyToOne
    private Product product;

    private Double sellerDiscount;
    private Double marketplaceDiscount;
    private Boolean approved = false;
}

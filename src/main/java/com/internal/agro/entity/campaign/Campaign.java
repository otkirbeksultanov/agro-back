package com.internal.agro.entity.campaign;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String shortDescription;
    private String imageUrl;
    private Double discountPercent;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean active = true;
    @Enumerated(EnumType.STRING)
    private CampaignType type;

    @ManyToOne
    private FarmerProfile farmer;

    @ManyToMany
    @JoinTable(
            name = "campaign_products",
            joinColumns = @JoinColumn(name = "campaign_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products;
}

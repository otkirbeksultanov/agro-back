package com.internal.agro.entity.order;

import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.entity.product.Product;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_order_id")
    private SubOrder subOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;
    private Integer quantity;
    private Double priceAtOrder;
    private Double originalPriceAtOrder;
    private Double subtotal;

    @Builder.Default
    private Boolean isPreorder = false;
    private LocalDate estimatedDelivery;
}

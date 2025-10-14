package com.internal.agro.entity.product;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"sku"}),
        @UniqueConstraint(columnNames = {"barcode"})
})@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String shortDescription;
    @Column(length = 5000)
    private String description;

    private Double price;
    private Integer stockQuantity;
    private Integer minOrderQuantity = 1;

    @Enumerated(EnumType.STRING)
    private UnitType unit;

    private String originRegion;
    private String originCity;
    private Boolean deliveryAvailable = false;

    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.DRAFT;

    private Integer viewsCount = 0;
    private Integer ordersCount = 0;

    private String slug;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(unique = true)
    private String barcode;

    @Column(columnDefinition = "json")
    private String additionalInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private FarmerProfile farmer;

    @ManyToMany
    @JoinTable(
            name = "product_categories",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Discount> discounts = new ArrayList<>();

    public Double getFinalPrice() {
        if (discounts == null || discounts.isEmpty()) {
            return price;
        }

        LocalDateTime now = LocalDateTime.now();

        return discounts.stream()
                .filter(d -> d.getStartDate().isBefore(now) && d.getEndDate().isAfter(now))
                .mapToDouble(d -> price * (1 - d.getDiscountPercent() / 100))
                .min()
                .orElse(price);
    }
}

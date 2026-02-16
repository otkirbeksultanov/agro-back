package com.internal.agro.entity.product;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.campaign.Campaign;
import com.internal.agro.entity.campaign.CampaignProduct;
import com.internal.agro.entity.category.Category;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "sku" }),
        @UniqueConstraint(columnNames = { "barcode" })
})
@Getter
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
    private Double finalPrice;
    private Integer stockQuantity;
    private LocalDate availableFrom;

    @Builder.Default
    private Integer minOrderQuantity = 1;

    @Enumerated(EnumType.STRING)
    private UnitType unit;

    @Builder.Default
    private Boolean isActive = true;

    @Builder.Default
    private Boolean isPerishable = false;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.DRAFT;

    @Builder.Default
    private Integer viewsCount = 0;

    @Builder.Default
    private Integer ordersCount = 0;

    private String slug;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(unique = true)
    private String barcode;

    @Column(columnDefinition = "json")
    @Type(JsonType.class)
    private Object additionalInfo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_type_id")
    private ProductType productType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_type_id")
    private ListingType listingType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private FarmerProfile farmer;

    @ManyToMany
    @JoinTable(name = "product_categories", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "category_id"))
    private List<Category> categories = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CampaignProduct> campaignProducts = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductAttribute> attributes = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductRating> ratings = new ArrayList<>();

    @OneToOne(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductLogistics logistics;

    public Double getAverageRating() {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }
        return ratings.stream()
                .mapToInt(ProductRating::getRating)
                .average()
                .orElse(0.0);
    }

    public String getMainImage() {
        String mainImageUrl = getImages().stream()
                .filter(ProductImage::getIsPrimary)
                .findFirst()
                .map(ProductImage::getUrl)
                .orElse(null);

        return mainImageUrl;
    }
}

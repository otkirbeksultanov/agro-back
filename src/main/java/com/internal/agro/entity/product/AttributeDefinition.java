package com.internal.agro.entity.product;


import com.internal.agro.entity.category.Category;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "attribute_definitions", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String unit;
    private String inputType;
    private boolean isRequired;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "attribute_options", schema = "public", joinColumns = @JoinColumn(name = "attribute_definition_id"))
    @Column(name = "option_value")
    @Builder.Default
    private java.util.List<String> options = new java.util.ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_type_id")
    private ProductType productType;
}

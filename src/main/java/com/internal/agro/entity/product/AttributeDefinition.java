package com.internal.agro.entity.product;


import com.internal.agro.entity.category.Category;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "attribute_definitions")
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

    @ElementCollection
    @CollectionTable(name = "attribute_options", joinColumns = @JoinColumn(name = "attribute_definition_id"))
    @Column(name = "option_value")
    @Builder.Default
    private java.util.List<String> options = new java.util.ArrayList<>();

    @ManyToMany(mappedBy = "attributeDefinitions")
    private Set<Category> categories = new HashSet<>();
}

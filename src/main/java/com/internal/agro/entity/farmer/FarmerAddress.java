package com.internal.agro.entity.farmer;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmer_addresses", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String city;

    private String district;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false, length = 500)
    private String fullAddress;

    @Column(precision = 10, scale = 7)
    private Double longitude;

    @Column(precision = 10, scale = 7)
    private Double latitude;

    private String notes;

    @OneToOne(mappedBy = "address")
    private FarmerProfile farmerProfile;
}

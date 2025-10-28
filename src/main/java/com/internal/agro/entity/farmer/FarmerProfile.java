package com.internal.agro.entity.farmer;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerProfile extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String farmName;
    private String description;

    private String facebook;
    private String twitter;
    private String linkedin;
    private String instagram;

    private Integer yearsOfExperience;
    private String specialization;
    private String farmSize;
    private String productionVolume;
    private String certification;
    private String workingHours;

    private String address;
    private Double latitude;
    private Double longitude;
    private String region;
    private String city;
    private String postalCode;

    private String userId;
    private String avatarUrl;
}

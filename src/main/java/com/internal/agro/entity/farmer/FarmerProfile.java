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
    private String address;
    private Double latitude;
    private Double longitude;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}

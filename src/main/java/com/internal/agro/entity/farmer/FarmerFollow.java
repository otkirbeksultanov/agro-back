package com.internal.agro.entity.farmer;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.customer.CustomerProfile;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmer_follows", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "customer_id", "farmer_id" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerFollow extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerProfile customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private FarmerProfile farmer;
}

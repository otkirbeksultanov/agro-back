package com.internal.agro.entity.customer;

import com.internal.agro.entity.Auditable;
import com.internal.agro.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerProfile extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;

    private String lastName;

    private String userId;

    private String phone;

    private String town;

    private String province;

    private String email;

    private String address;

    private String avatarUrl;
}

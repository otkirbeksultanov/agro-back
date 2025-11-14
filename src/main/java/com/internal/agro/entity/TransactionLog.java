package com.internal.agro.entity;

import com.internal.agro.entity.farmer.FarmerProfile;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private FarmerProfile farmer;

    private Double amount;

    private Double commission;

    private String type;

    private LocalDateTime createdAt = LocalDateTime.now();

    private Long orderId;
}


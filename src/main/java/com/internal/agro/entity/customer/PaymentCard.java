package com.internal.agro.entity.customer;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payment_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cardNumber; // masked: **** **** **** 4242

    @Column(nullable = false)
    private String lastFourDigits;

    @Column(nullable = false)
    private String cardHolder;

    @Column(nullable = false)
    private String expiryDate;

    @Column(nullable = false)
    private String cardType; // visa, mastercard, generic

    private boolean isDefault = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_profile_id", nullable = false)
    private CustomerProfile customerProfile;
}

package com.internal.agro.entity.farmer;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerFinanceSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private FarmerProfile farmer;

    private Boolean autoTransferToCard;
    private Boolean keepOnMarketplaceBalance;
    private String defaultCardNumber;
    private Double minimumWithdrawalAmount;
}

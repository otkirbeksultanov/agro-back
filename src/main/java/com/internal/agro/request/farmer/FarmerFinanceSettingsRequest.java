package com.internal.agro.request.farmer;

import lombok.Data;

@Data
public class FarmerFinanceSettingsRequest {
    private Boolean autoTransferToCard;
    private Boolean keepOnMarketplaceBalance;
    private String defaultCardNumber;
    private Double minimumWithdrawalAmount;
}


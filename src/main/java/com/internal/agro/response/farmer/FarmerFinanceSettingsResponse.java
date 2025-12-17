package com.internal.agro.response.farmer;

import lombok.Data;

@Data
public class FarmerFinanceSettingsResponse {
    private Boolean autoTransferToCard;
    private Boolean keepOnMarketplaceBalance;
    private String defaultCardNumber;
    private Double minimumWithdrawalAmount;
}


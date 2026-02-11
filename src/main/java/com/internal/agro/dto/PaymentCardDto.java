package com.internal.agro.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PaymentCardDto {
    private Long id;
    private String cardNumber;
    private String lastFourDigits;
    private String cardHolder;
    private String expiryDate;
    private String cardType;

    @JsonProperty("default")
    private boolean isDefault;
}

package com.internal.agro.service;

import com.internal.agro.dto.PaymentCardDto;

import java.util.List;

public interface PaymentCardService {
    List<PaymentCardDto> getMyCards();
    PaymentCardDto addCard(PaymentCardDto dto);
    List<PaymentCardDto> setDefaultCard(Long id);
    void deleteCard(Long id);
}

package com.internal.agro.service.implementations;

import com.internal.agro.dto.PaymentCardDto;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.customer.PaymentCard;
import com.internal.agro.exception.BusinessException;
import com.internal.agro.repository.PaymentCardRepository;
import com.internal.agro.service.PaymentCardService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentCardServiceImpl implements PaymentCardService {

    private final PaymentCardRepository paymentCardRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional(readOnly = true)
    public List<PaymentCardDto> getMyCards() {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        return paymentCardRepository.findByCustomerProfileOrderByIsDefaultDesc(customer)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentCardDto addCard(PaymentCardDto dto) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();

        String rawNumber = dto.getCardNumber().replaceAll("\\s", "");
        String lastFour = rawNumber.length() >= 4 ? rawNumber.substring(rawNumber.length() - 4) : rawNumber;
        String masked = "**** **** **** " + lastFour;

        String cardType = detectCardType(rawNumber);

        // If first card or explicitly default, make it default
        List<PaymentCard> existingCards = paymentCardRepository.findByCustomerProfile(customer);
        boolean shouldBeDefault = existingCards.isEmpty() || dto.isDefault();

        if (shouldBeDefault) {
            existingCards.forEach(c -> {
                c.setDefault(false);
                paymentCardRepository.save(c);
            });
        }

        PaymentCard card = PaymentCard.builder()
                .cardNumber(masked)
                .lastFourDigits(lastFour)
                .cardHolder(dto.getCardHolder())
                .expiryDate(dto.getExpiryDate())
                .cardType(cardType)
                .isDefault(shouldBeDefault)
                .customerProfile(customer)
                .build();

        PaymentCard saved = paymentCardRepository.save(card);
        return toDto(saved);
    }

    @Override
    public List<PaymentCardDto> setDefaultCard(Long id) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        List<PaymentCard> cards = paymentCardRepository.findByCustomerProfile(customer);

        PaymentCard target = cards.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Card not found"));

        cards.forEach(c -> {
            c.setDefault(c.getId().equals(id));
            paymentCardRepository.save(c);
        });

        return paymentCardRepository.findByCustomerProfileOrderByIsDefaultDesc(customer)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteCard(Long id) {
        CustomerProfile customer = securityUtils.getCurrentCustomer();
        PaymentCard card = paymentCardRepository.findById(id)
                .filter(c -> c.getCustomerProfile().equals(customer))
                .orElseThrow(() -> new BusinessException("Card not found"));

        paymentCardRepository.delete(card);
    }

    private String detectCardType(String number) {
        if (number.startsWith("4")) return "visa";
        if (number.startsWith("5") || number.startsWith("2")) return "mastercard";
        return "generic";
    }

    private PaymentCardDto toDto(PaymentCard card) {
        PaymentCardDto dto = new PaymentCardDto();
        dto.setId(card.getId());
        dto.setCardNumber(card.getCardNumber());
        dto.setLastFourDigits(card.getLastFourDigits());
        dto.setCardHolder(card.getCardHolder());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setCardType(card.getCardType());
        dto.setDefault(card.isDefault());
        return dto;
    }
}

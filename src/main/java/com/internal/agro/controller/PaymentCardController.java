package com.internal.agro.controller;

import com.internal.agro.dto.PaymentCardDto;
import com.internal.agro.service.PaymentCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payment-cards")
@RequiredArgsConstructor
public class PaymentCardController {

    private final PaymentCardService paymentCardService;

    @GetMapping
    public ResponseEntity<List<PaymentCardDto>> getMyCards() {
        return ResponseEntity.ok(paymentCardService.getMyCards());
    }

    @PostMapping
    public ResponseEntity<PaymentCardDto> addCard(@RequestBody PaymentCardDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentCardService.addCard(dto));
    }

    @PatchMapping("/{id}/default")
    public ResponseEntity<List<PaymentCardDto>> setDefaultCard(@PathVariable Long id) {
        return ResponseEntity.ok(paymentCardService.setDefaultCard(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        paymentCardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}

package com.internal.agro.controller;

import com.internal.agro.dto.ChatMessageDto;
import com.internal.agro.dto.SupportTicketDto;
import com.internal.agro.request.ChatMessageRequest;
import com.internal.agro.request.CreateTicketRequest;
import com.internal.agro.service.SupportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/support")
@RequiredArgsConstructor
public class SupportController {

    private final SupportService supportService;

    @PostMapping("/tickets")
    public ResponseEntity<SupportTicketDto> createTicket(@RequestBody CreateTicketRequest request) {
        // Determine user type from authorities if needed, or just use a default
        // For now, let's assume we can differentiate by role or just pass it in
        String userType = "CUSTOMER"; // Default
        // Logic to detect user type should ideally be in service or here via security context
        return ResponseEntity.ok(supportService.createTicket(request, userType));
    }

    @PostMapping("/farmer/tickets")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<SupportTicketDto> createFarmerTicket(@RequestBody CreateTicketRequest request) {
        return ResponseEntity.ok(supportService.createTicket(request, "FARMER"));
    }

    @GetMapping("/tickets")
    @PreAuthorize("hasAnyRole('FARMER', 'CUSTOMER')")
    public ResponseEntity<List<SupportTicketDto>> getMyTickets(@RequestParam(required = false) String userType) {
        return ResponseEntity.ok(supportService.getMyTickets(userType));
    }

    @GetMapping("/tickets/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'CUSTOMER')")
    public ResponseEntity<SupportTicketDto> getTicket(@PathVariable Long id) {
        return ResponseEntity.ok(supportService.getTicket(id));
    }

    @GetMapping("/tickets/{id}/messages")
    @PreAuthorize("hasAnyRole('FARMER', 'CUSTOMER')")
    public ResponseEntity<List<ChatMessageDto>> getChatMessages(@PathVariable Long id) {
        return ResponseEntity.ok(supportService.getChatMessages(id));
    }

    @PostMapping("/tickets/{id}/messages")
    @PreAuthorize("hasAnyRole('FARMER', 'CUSTOMER')")
    public ResponseEntity<ChatMessageDto> sendMessage(
            @PathVariable Long id, 
            @RequestBody ChatMessageRequest request) {
        return ResponseEntity.ok(supportService.sendMessage(id, request.getContent(), request.getImageUrl()));
    }
}


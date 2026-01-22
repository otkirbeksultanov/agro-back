package com.internal.agro.controller;

import com.internal.agro.entity.SupportTicket;
import com.internal.agro.service.SupportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {

    private final SupportService supportService;

    @PostMapping("/tickets")
    public ResponseEntity<SupportTicket> createTicket(@RequestBody SupportTicket ticket,
            Authentication authentication) {
        // Set user info from JWT
        ticket.setUserId(authentication.getName());
        // Temporarily hardcode user info or fetch from session if available
        // Usually, we'd fetch the Customer/Farmer profile here to get the full name
        return ResponseEntity.ok(supportService.createTicket(ticket));
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<SupportTicket>> getMyTickets(Authentication authentication) {
        return ResponseEntity.ok(supportService.getUserTickets(authentication.getName()));
    }
}

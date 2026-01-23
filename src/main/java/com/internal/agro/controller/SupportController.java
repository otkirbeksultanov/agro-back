package com.internal.agro.controller;

import com.internal.agro.entity.SupportTicket;
import com.internal.agro.service.SupportService;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {

    private final SupportService supportService;
    private final SecurityUtils securityUtils;

    @PostMapping("/tickets")
    public ResponseEntity<SupportTicket> createTicket(@RequestBody SupportTicket ticket) {
        // Set user info from JWT using SecurityUtils
        ticket.setUserId(securityUtils.getCurrentUserId());
        // Temporarily hardcode user info or fetch from session if available
        // Usually, we'd fetch the Customer/Farmer profile here to get the full name
        return ResponseEntity.ok(supportService.createTicket(ticket));
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<SupportTicket>> getMyTickets() {
        return ResponseEntity.ok(supportService.getUserTickets(securityUtils.getCurrentUserId()));
    }
}

package com.internal.agro.service;

import com.internal.agro.entity.SupportTicket;
import com.internal.agro.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupportService {

    private final SupportTicketRepository ticketRepository;

    public SupportTicket createTicket(SupportTicket ticket) {
        return ticketRepository.save(ticket);
    }

    public List<SupportTicket> getUserTickets(String userId) {
        return ticketRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}

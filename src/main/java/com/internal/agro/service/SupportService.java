package com.internal.agro.service;

import com.internal.agro.entity.SupportTicket;
import com.internal.agro.entity.customer.CustomerProfile;
import com.internal.agro.entity.farmer.FarmerProfile;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupportService {

    private final SupportTicketRepository ticketRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final FarmerProfileRepository farmerProfileRepository;

    public SupportTicket createTicket(SupportTicket ticket) {
        enrichUserInfo(ticket);
        return ticketRepository.save(ticket);
    }

    private void enrichUserInfo(SupportTicket ticket) {
        String userId = ticket.getUserId();
        if (userId == null)
            return;

        if ("CUSTOMER".equalsIgnoreCase(ticket.getUserType())) {
            customerProfileRepository.findByUserId(userId).ifPresent(profile -> {
                StringBuilder nameBuilder = new StringBuilder();
                if (profile.getFirstName() != null)
                    nameBuilder.append(profile.getFirstName());
                if (profile.getLastName() != null) {
                    if (nameBuilder.length() > 0)
                        nameBuilder.append(" ");
                    nameBuilder.append(profile.getLastName());
                }

                String contact = profile.getPhone() != null ? profile.getPhone() : profile.getEmail();
                String finalName;
                if (nameBuilder.length() > 0) {
                    finalName = nameBuilder.toString() + (contact != null ? " (" + contact + ")" : "");
                } else {
                    finalName = contact;
                }

                if (finalName != null && !finalName.trim().isEmpty()) {
                    ticket.setUserName(finalName);
                }
            });
        } else if ("FARMER".equalsIgnoreCase(ticket.getUserType())) {
            farmerProfileRepository.findByUserId(userId).ifPresent(profile -> {
                String name = profile.getOfficialContactFio();
                if (name == null || name.trim().isEmpty()) {
                    name = profile.getFarmName();
                }

                String contact = profile.getContactPhone() != null ? profile.getContactPhone()
                        : profile.getContactEmail();
                String finalName;
                if (name != null && !name.trim().isEmpty()) {
                    finalName = name + (contact != null ? " (" + contact + ")" : "");
                } else {
                    finalName = contact;
                }

                if (finalName != null && !finalName.trim().isEmpty()) {
                    ticket.setUserName(finalName);
                }
            });
        }
    }

    public List<SupportTicket> getUserTickets(String userId) {
        return ticketRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}

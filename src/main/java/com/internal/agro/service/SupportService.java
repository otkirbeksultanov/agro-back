package com.internal.agro.service;

import com.internal.agro.dto.ChatMessageDto;
import com.internal.agro.dto.SupportTicketDto;
import com.internal.agro.entity.ChatMessage;
import com.internal.agro.entity.SupportTicket;
import com.internal.agro.enums.SenderType;
import com.internal.agro.enums.TicketStatus;
import com.internal.agro.repository.ChatMessageRepository;
import com.internal.agro.repository.CustomerProfileRepository;
import com.internal.agro.repository.FarmerProfileRepository;
import com.internal.agro.repository.SupportTicketRepository;
import com.internal.agro.request.CreateTicketRequest;
import com.internal.agro.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupportService {

    private final SupportTicketRepository ticketRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final SecurityUtils securityUtils;

    @Transactional
    public SupportTicketDto createTicket(CreateTicketRequest request, String userType) {
        String userId = null;
        try {
            userId = securityUtils.getCurrentUserId();
        } catch (Exception ignored) {
            // Not authenticated, will be handled as guest below
        }
        
        SupportTicket ticket = SupportTicket.builder()
                .userId(userId)
                .userType(userId != null ? userType : "GUEST")
                .subject(request.getSubject())
                .description(request.getDescription())
                .status(TicketStatus.OPEN)
                .build();

        if (userId != null) {
            enrichUserInfo(ticket);
        } else {
            ticket.setUserName(request.getName());
            ticket.setGuestEmail(request.getEmail());
        }

        SupportTicket saved = ticketRepository.save(ticket);
        
        // Create initial message from description
        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            chatMessageRepository.save(ChatMessage.builder()
                    .ticketId(saved.getId())
                    .senderId(userId != null ? userId : "GUEST")
                    .senderName(ticket.getUserName())
                    .senderType(SenderType.USER)
                    .content(request.getDescription())
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        return mapToDto(saved);
    }

    public List<SupportTicketDto> getMyTickets(String userType) {
        String userId = securityUtils.getCurrentUserId();
        if (userType == null || userType.isBlank()) {
            return ticketRepository.findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
        }
        return ticketRepository.findByUserIdAndUserTypeOrderByCreatedAtDesc(userId, userType)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public SupportTicketDto getTicket(Long id) {
        SupportTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        // Check ownership
        if (!ticket.getUserId().equals(securityUtils.getCurrentUserId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToDto(ticket);
    }

    public List<ChatMessageDto> getChatMessages(Long ticketId) {
        // Check ticket ownership
        getTicket(ticketId); 
        
        return chatMessageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(this::mapMessageToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ChatMessageDto sendMessage(Long ticketId, String content, String imageUrl) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        if (!ticket.getUserId().equals(securityUtils.getCurrentUserId())) {
            throw new RuntimeException("Unauthorized");
        }

        ChatMessage message = ChatMessage.builder()
                .ticketId(ticketId)
                .senderId(ticket.getUserId())
                .senderName(ticket.getUserName())
                .senderType(SenderType.USER)
                .content(content)
                .imageUrl(imageUrl)
                .createdAt(LocalDateTime.now())
                .build();

        ChatMessage saved = chatMessageRepository.save(message);
        
        // Update ticket's updatedAt
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketRepository.save(ticket);
        
        return mapMessageToDto(saved);
    }

    private void enrichUserInfo(SupportTicket ticket) {
        String userId = ticket.getUserId();
        if (userId == null)
            return;

        if ("CUSTOMER".equalsIgnoreCase(ticket.getUserType())) {
            customerProfileRepository.findByUserId(userId).ifPresent(profile -> {
                String name = profile.getFirstName() + " " + (profile.getLastName() != null ? profile.getLastName() : "");
                ticket.setUserName(name.trim());
            });
        } else if ("FARMER".equalsIgnoreCase(ticket.getUserType())) {
            farmerProfileRepository.findByUserId(userId).ifPresent(profile -> {
                String name = profile.getOfficialContactFio();
                if (name == null || name.trim().isEmpty()) {
                    name = profile.getFarmName();
                }
                ticket.setUserName(name);
            });
        }
    }

    private SupportTicketDto mapToDto(SupportTicket ticket) {
        return SupportTicketDto.builder()
                .id(ticket.getId())
                .userId(ticket.getUserId())
                .userName(ticket.getUserName())
                .guestEmail(ticket.getGuestEmail())
                .userType(ticket.getUserType())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .assignedAdminName(ticket.getAssignedAdminName())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

    private ChatMessageDto mapMessageToDto(ChatMessage message) {
        return ChatMessageDto.builder()
                .id(message.getId())
                .ticketId(message.getTicketId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .senderType(message.getSenderType())
                .content(message.getContent())
                .imageUrl(message.getImageUrl())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }
}


package com.internal.agro.request;

import lombok.Data;

@Data
public class CreateTicketRequest {
    private String subject;
    private String description;
    private String name;
    private String email;
}

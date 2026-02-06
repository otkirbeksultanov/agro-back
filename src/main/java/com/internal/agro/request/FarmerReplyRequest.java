package com.internal.agro.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FarmerReplyRequest {
    @NotBlank(message = "Ответ не может быть пустым")
    @Size(max = 2000, message = "Ответ не может превышать 2000 символов")
    private String reply;
}

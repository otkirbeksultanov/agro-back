package com.internal.agro.request;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isActive;
    private Long parentId;

    private MultipartFile image;
}

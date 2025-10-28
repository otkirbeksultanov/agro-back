package com.internal.agro.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryInfo {
    private Long id;
    private String name;
    private Long parentId;
}

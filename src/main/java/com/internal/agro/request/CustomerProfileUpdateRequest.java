package com.internal.agro.request;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerProfileUpdateRequest {
    private String phone;
    private String town;
    private String province;
    private String address;
}

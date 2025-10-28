package com.internal.agro.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCustomerProfile {
    private String firstName;
    private String lastName;
    private String phone;
    private String town;
    private String province;
    private String address;
}

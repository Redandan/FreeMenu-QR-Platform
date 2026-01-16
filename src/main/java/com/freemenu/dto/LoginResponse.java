package com.freemenu.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String email;
    private String name;
    private Long merchantId;
}

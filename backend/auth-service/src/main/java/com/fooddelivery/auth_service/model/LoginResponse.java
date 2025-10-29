package com.fooddelivery.auth_service.model;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Role role;

    public LoginResponse(String token, Role role) {
        this.token = token;
        this.role = role;
    }
}

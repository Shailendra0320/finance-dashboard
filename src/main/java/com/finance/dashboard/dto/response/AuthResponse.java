package com.finance.dashboard.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String token;
    private String email;
    private String name;
    private String role;
    @Builder.Default
    private String tokenType = "Bearer";
}
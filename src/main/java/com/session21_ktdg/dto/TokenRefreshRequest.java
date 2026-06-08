package com.session21_ktdg.dto;

import lombok.Data;

@Data
public class TokenRefreshRequest {
    private String refreshToken;
}

package com.ahmadrezagh671.JwtTestProject.models.requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRefreshRequest {
    private String refreshToken, deviceModel, timezone;
}

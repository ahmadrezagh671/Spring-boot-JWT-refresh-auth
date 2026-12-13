package com.ahmadrezagh671.JwtTestProject.models.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionResponse {
    private String id, deviceModel, timezone;
    private Date loginDate, lastRefreshDate;
    private boolean current;
}

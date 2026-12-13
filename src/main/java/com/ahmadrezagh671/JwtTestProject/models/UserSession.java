package com.ahmadrezagh671.JwtTestProject.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "sessions")
public class UserSession {

    @Id
    ObjectId id;

    @Indexed
    ObjectId userId;

    @Indexed(unique = true)
    String sessionId;

    String deviceModel, timezone;
    Date loginDate, lastRefreshDate;
    SessionStatus status;
}

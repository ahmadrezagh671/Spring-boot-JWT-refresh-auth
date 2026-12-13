package com.ahmadrezagh671.JwtTestProject.repository;

import com.ahmadrezagh671.JwtTestProject.models.SessionStatus;
import com.ahmadrezagh671.JwtTestProject.models.UserSession;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends MongoRepository<UserSession, ObjectId> {

    Optional<UserSession> findByIdAndUserIdAndStatus(ObjectId id, ObjectId userId, SessionStatus status);
    Optional<UserSession> findByUserIdAndSessionIdAndStatus(ObjectId userId, String sessionId, SessionStatus status);
    List<UserSession> findByUserIdAndStatus(ObjectId userId, SessionStatus status);

}

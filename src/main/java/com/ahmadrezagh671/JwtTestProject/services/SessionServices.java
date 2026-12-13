package com.ahmadrezagh671.JwtTestProject.services;

import com.ahmadrezagh671.JwtTestProject.models.SessionStatus;
import com.ahmadrezagh671.JwtTestProject.models.UserSession;
import com.ahmadrezagh671.JwtTestProject.models.requests.UserRefreshRequest;
import com.ahmadrezagh671.JwtTestProject.models.responses.AuthResponse;
import com.ahmadrezagh671.JwtTestProject.models.responses.SessionResponse;
import com.ahmadrezagh671.JwtTestProject.repository.SessionRepository;
import com.ahmadrezagh671.JwtTestProject.security.JwtService;
import com.ahmadrezagh671.JwtTestProject.security.MyUserDetails;
import io.jsonwebtoken.JwtException;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class SessionServices {

    private static final long MIN_SESSION_AGE_MS = 24 * 60 * 60 * 1000L;

    @Autowired
    SessionRepository sessionRepository;

    @Autowired
    private JwtService jwtService;

    public AuthResponse createSession(String userId, String deviceModel, String timezone) {
        validateDevice(deviceModel, timezone);

        Date now = new Date();
        UserSession session = new UserSession(
                new ObjectId(),
                new ObjectId(userId),
                generateSessionId(),
                deviceModel,
                timezone,
                now,
                now,
                SessionStatus.ACTIVE
        );

        sessionRepository.save(session);
        return buildAuthResponse(session);
    }

    public AuthResponse refresh(UserRefreshRequest request) {
        validateDevice(request.getDeviceModel(), request.getTimezone());

        UserSession session = findSessionByRefreshToken(request.getRefreshToken());

        if (!session.getDeviceModel().equals(request.getDeviceModel())
                || !session.getTimezone().equals(request.getTimezone())) {
            session.setStatus(SessionStatus.DEVICE_MISMATCH);
            sessionRepository.save(session);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is not active.");
        }

        session.setSessionId(generateSessionId());
        session.setLastRefreshDate(new Date());
        sessionRepository.save(session);

        return buildAuthResponse(session);
    }

    public void logout(MyUserDetails userDetails) {
        UserSession session = getCurrentSession(userDetails);
        session.setStatus(SessionStatus.LOGGED_OUT);
        sessionRepository.save(session);
    }

    public List<SessionResponse> getActiveSessions(MyUserDetails userDetails) {
        UserSession currentSession = getCurrentSession(userDetails);

        return sessionRepository.findByUserIdAndStatus(currentSession.getUserId(), SessionStatus.ACTIVE)
                .stream()
                .map(session -> new SessionResponse(
                        session.getId().toHexString(),
                        session.getDeviceModel(),
                        session.getTimezone(),
                        session.getLoginDate(),
                        session.getLastRefreshDate(),
                        session.getId().equals(currentSession.getId())
                ))
                .toList();
    }

    public void inactiveSession(MyUserDetails userDetails, String targetId) {
        UserSession currentSession = getCurrentSession(userDetails);

        if (currentSession.getLoginDate().after(new Date(System.currentTimeMillis() - MIN_SESSION_AGE_MS))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your session must be logged in for more than a day.");
        }

        if (!ObjectId.isValid(targetId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found.");
        }

        ObjectId targetObjectId = new ObjectId(targetId);

        if (targetObjectId.equals(currentSession.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use logout to end your current session.");
        }

        UserSession target = sessionRepository
                .findByIdAndUserIdAndStatus(targetObjectId, currentSession.getUserId(), SessionStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found."));

        target.setStatus(SessionStatus.INACTIVED_BY_OTHER_SESSION);
        sessionRepository.save(target);
    }

    private UserSession findSessionByRefreshToken(String refreshToken) {
        try {
            if (!jwtService.isRefreshToken(refreshToken)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or expired.");
            }

            ObjectId userId = new ObjectId(jwtService.extractUserId(refreshToken));
            String sessionId = jwtService.extractSessionId(refreshToken);

            return sessionRepository
                    .findByUserIdAndSessionIdAndStatus(userId, sessionId, SessionStatus.ACTIVE)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is not active."));

        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or expired.");
        }
    }

    private UserSession getCurrentSession(MyUserDetails userDetails) {
        return sessionRepository
                .findByIdAndUserIdAndStatus(
                        new ObjectId(userDetails.getSessionRef()),
                        new ObjectId(userDetails.getId()),
                        SessionStatus.ACTIVE
                )
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is not active."));
    }

    private AuthResponse buildAuthResponse(UserSession session) {
        String userId = session.getUserId().toHexString();

        return new AuthResponse(
                jwtService.generateAccessToken(userId, session.getId().toHexString()),
                jwtService.generateRefreshToken(userId, session.getSessionId())
        );
    }

    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }

    private void validateDevice(String deviceModel, String timezone) {
        if (!StringUtils.hasText(deviceModel) || !StringUtils.hasText(timezone)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Device model and timezone are required.");
        }
    }

}

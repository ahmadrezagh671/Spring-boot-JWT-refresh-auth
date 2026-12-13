package com.ahmadrezagh671.JwtTestProject.services;

import com.ahmadrezagh671.JwtTestProject.models.MyUser;
import com.ahmadrezagh671.JwtTestProject.models.MyUserRole;
import com.ahmadrezagh671.JwtTestProject.models.requests.UserLoginRequest;
import com.ahmadrezagh671.JwtTestProject.models.requests.UserRegisterRequest;
import com.ahmadrezagh671.JwtTestProject.models.responses.AuthResponse;
import com.ahmadrezagh671.JwtTestProject.repository.UserRepository;
import com.ahmadrezagh671.JwtTestProject.security.MyUserDetails;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;

@Service
public class UserServices {

    @Autowired
    UserRepository userRepository;

    @Autowired
    AuthenticationManager authManager;

    @Autowired
    private SessionServices sessionServices;

    @Autowired
    private PasswordEncoder encoder;

    public void register(UserRegisterRequest request){
        MyUser myUser = new MyUser(
                new ObjectId(),
                request.getUsername(),
                null,
                encoder.encode(request.getPassword()),
                new Date(),
                MyUserRole.USER
        );

        userRepository.save(myUser);
    }

    public AuthResponse verifyLogin(UserLoginRequest request) {
        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        if (authentication.isAuthenticated()) {
            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
            return sessionServices.createSession(userDetails.getId(), request.getDeviceModel(), request.getTimezone());
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "You are not Authorized.");
        }
    }

    public boolean isUsernameUsed(String username) {
        return userRepository.existsByUsername(username);
    }
}

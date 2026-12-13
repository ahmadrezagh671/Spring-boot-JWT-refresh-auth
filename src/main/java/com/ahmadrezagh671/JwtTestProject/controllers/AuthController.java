package com.ahmadrezagh671.JwtTestProject.controllers;

import com.ahmadrezagh671.JwtTestProject.models.requests.UserLoginRequest;
import com.ahmadrezagh671.JwtTestProject.models.requests.UserRefreshRequest;
import com.ahmadrezagh671.JwtTestProject.models.requests.UserRegisterRequest;
import com.ahmadrezagh671.JwtTestProject.models.responses.AuthResponse;
import com.ahmadrezagh671.JwtTestProject.security.MyUserDetails;
import com.ahmadrezagh671.JwtTestProject.services.SessionServices;
import com.ahmadrezagh671.JwtTestProject.services.UserServices;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserServices userServices;

    @Autowired
    SessionServices sessionServices;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserRegisterRequest request){
        if (userServices.isUsernameUsed(request.getUsername())){
            return new ResponseEntity<>("Username not allowed.",HttpStatus.CONFLICT);
        }

        userServices.register(request);
        return new ResponseEntity<>("You have successfully registered!",HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody UserLoginRequest request){
        return new ResponseEntity<>(userServices.verifyLogin(request),HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody UserRefreshRequest request){
        return new ResponseEntity<>(sessionServices.refresh(request),HttpStatus.OK);
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> logout(@AuthenticationPrincipal MyUserDetails userDetails){
        sessionServices.logout(userDetails);
        return new ResponseEntity<>("You have successfully logged out.",HttpStatus.OK);
    }

}

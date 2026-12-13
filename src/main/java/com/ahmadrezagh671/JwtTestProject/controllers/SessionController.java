package com.ahmadrezagh671.JwtTestProject.controllers;

import com.ahmadrezagh671.JwtTestProject.models.responses.SessionResponse;
import com.ahmadrezagh671.JwtTestProject.security.MyUserDetails;
import com.ahmadrezagh671.JwtTestProject.services.SessionServices;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    @Autowired
    SessionServices sessionServices;

    @GetMapping
    public ResponseEntity<List<SessionResponse>> getActiveSessions(@AuthenticationPrincipal MyUserDetails userDetails){
        return new ResponseEntity<>(sessionServices.getActiveSessions(userDetails),HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> inactiveSession(@AuthenticationPrincipal MyUserDetails userDetails, @PathVariable String id){
        sessionServices.inactiveSession(userDetails,id);
        return new ResponseEntity<>("Session has been inactivated.",HttpStatus.OK);
    }

}

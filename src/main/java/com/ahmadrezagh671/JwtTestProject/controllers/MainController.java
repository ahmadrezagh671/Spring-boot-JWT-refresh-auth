package com.ahmadrezagh671.JwtTestProject.controllers;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MainController {

    @GetMapping("/")
    @SecurityRequirement(name = "bearerAuth")
    public String index(){
        return "App is up and ready.";
    }

}

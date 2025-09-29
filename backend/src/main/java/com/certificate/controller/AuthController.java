package com.certificate.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.certificate.dto.AuthRequest;
import com.certificate.dto.AuthResponse;
import com.certificate.service.AuthenticationService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        var user = authenticationService.register(request.getUsername(), request.getEmail(), request.getPassword());
        var jwtToken = authenticationService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(new AuthResponse(jwtToken, user));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        var jwtToken = authenticationService.login(request.getEmail(), request.getPassword());
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }
}

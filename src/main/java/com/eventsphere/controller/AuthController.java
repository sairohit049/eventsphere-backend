//package com.eventsphere.controller;
//
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.CrossOrigin;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.eventsphere.dto.AuthResponse;
//import com.eventsphere.dto.GoogleLoginRequest;
//import com.eventsphere.dto.LoginRequest;
//import com.eventsphere.service.AuthService;
//
//@RestController
//@RequestMapping("/api/auth")
//@CrossOrigin(origins = "http://localhost:5173")
//public class AuthController {
//
//    private final AuthService authService;
//
//    public AuthController(AuthService authService) {
//        this.authService = authService;
//    }
//
//    // Normal login
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(
//            @RequestBody LoginRequest request) {
//
//        AuthResponse response = authService.login(request);
//
//        return ResponseEntity.ok(response);
//    }
//
//    // Google login
//    @PostMapping("/google")
//    public ResponseEntity<AuthResponse> googleLogin(
//            @RequestBody GoogleLoginRequest request) {
//
//        AuthResponse response =
//                authService.loginWithGoogle(request.getIdToken());
//
//        return ResponseEntity.ok(response);
//    }
//    
//    
//}




package com.eventsphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eventsphere.dto.AuthResponse;
import com.eventsphere.dto.GoogleLoginRequest;
import com.eventsphere.dto.LoginRequest;
import com.eventsphere.service.AuthService;

@RestController
@RequestMapping("/api/auth")
//@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Normal Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    // Google Login
    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(
            @RequestBody GoogleLoginRequest request) {

        AuthResponse response =
                authService.loginWithGoogle(request.getIdToken());

        return ResponseEntity.ok(response);
    }
}

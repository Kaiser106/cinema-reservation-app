package com.cinema.presentation.controller;

import com.cinema.application.features.auth.commands.login.LoginUserCommand;
import com.cinema.application.features.auth.commands.login.LoginUserCommandHandler;
import com.cinema.application.features.auth.commands.register.RegisterUserCommand;
import com.cinema.application.features.auth.commands.register.RegisterUserCommandHandler;
import com.cinema.presentation.dto.request.auth.LoginRequest;
import com.cinema.presentation.dto.request.auth.RegisterRequest;
import com.cinema.presentation.dto.response.ApiResponse;
import com.cinema.presentation.security.ratelimit.LoginRateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RegisterUserCommandHandler registerHandler;
    private final LoginUserCommandHandler loginHandler;

    public AuthController(RegisterUserCommandHandler registerHandler, LoginUserCommandHandler loginHandler) {
        this.registerHandler = registerHandler;
        this.loginHandler = loginHandler;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, String>>> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        String id = registerHandler.handle(new RegisterUserCommand(request.email(), request.password(), request.fullName(), request.phone()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(Map.of("userId", id), http.getRequestURI()));
    }

    // Logout is handled by Spring Security at POST /api/auth/logout (JSESSIONID cookie is cleared).
    @LoginRateLimiter
    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody LoginRequest request) {
        loginHandler.handle(new LoginUserCommand(request.email(), request.password()));
        return ResponseEntity.ok().build();
    }
}

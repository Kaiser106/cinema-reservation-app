package com.cinema.presentation.controller;

import com.cinema.application.features.point.queries.get.GetUserPointsQueryHandler;
import com.cinema.infrastructure.security.SecurityUserDetails;
import com.cinema.presentation.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointController {
    private final GetUserPointsQueryHandler getUserPointsQueryHandler;

    public PointController(GetUserPointsQueryHandler getUserPointsQueryHandler) {
        this.getUserPointsQueryHandler = getUserPointsQueryHandler;
    }

    @GetMapping
    public ApiResponse<Map<String, Integer>> points(Authentication auth, HttpServletRequest req) {
        SecurityUserDetails p = (SecurityUserDetails) auth.getPrincipal();
        return ApiResponse.ok(Map.of("points", getUserPointsQueryHandler.handle(p.userId())), req.getRequestURI());
    }
}

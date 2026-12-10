package com.cinema.application.features.auth.ports;

public interface AuthenticationPort {
    void authenticate(String email, String password);
}

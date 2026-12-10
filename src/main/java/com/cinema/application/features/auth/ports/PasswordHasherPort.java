package com.cinema.application.features.auth.ports;

public interface PasswordHasherPort {
    String hash(String raw);
}

package com.cinema.presentation.security.ratelimit;

public class LoginAttemptExceededException extends RuntimeException {
    public LoginAttemptExceededException() {
        super("");
    }
}

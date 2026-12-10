package com.cinema.application.auth;

import com.cinema.application.features.auth.commands.login.LoginUserCommand;
import com.cinema.application.features.auth.commands.login.LoginUserCommandHandler;
import com.cinema.application.features.auth.ports.AuthenticationPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoginUserCommandHandlerTest {
    @Mock AuthenticationPort authenticationPort;
    @InjectMocks LoginUserCommandHandler handler;

    @Test
    void shouldDelegateCredentialsToAuthenticationPort() {
        assertNull(handler.handle(new LoginUserCommand("a@a.com", "12345678")));

        verify(authenticationPort).authenticate("a@a.com", "12345678");
    }

    @Test
    void shouldPropagateAuthenticationFailure() {
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationPort).authenticate("a@a.com", "bad");

        assertThrows(BadCredentialsException.class,
                () -> handler.handle(new LoginUserCommand("a@a.com", "bad")));
    }
}

package com.cinema.application.features.auth.commands.login;

import com.cinema.application.cqrs.CommandHandler;
import com.cinema.application.features.auth.ports.AuthenticationPort;
import org.springframework.stereotype.Component;

@Component
public class LoginUserCommandHandler implements CommandHandler<LoginUserCommand, Void> {
    private final AuthenticationPort authenticationPort;

    public LoginUserCommandHandler(AuthenticationPort authenticationPort) {
        this.authenticationPort = authenticationPort;
    }

    @Override
    public Void handle(LoginUserCommand command) {
        authenticationPort.authenticate(command.email(), command.password());
        return null;
    }
}

package com.planora.backend.auth.application.user.login;

public record LoginUserCommand(
    String identifier,
    String password
) {
}

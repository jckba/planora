package com.planora.backend.auth.application.oauth;

public record LoginUserInfo(
    String email,
    String firstName,
    String lastName
) {
}

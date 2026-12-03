package com.planora.backend.auth.api.dto.login;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoginResponse(
    String token,
    String tokenType,
    long expiresIn,
    OnBoardingNextStep nextStep,
    LoginUserInfo user
) {
    public record LoginUserInfo(
        String email,
        String firstName,
        String lastName
    ) {
    }
}

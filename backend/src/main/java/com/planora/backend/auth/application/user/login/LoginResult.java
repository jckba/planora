package com.planora.backend.auth.application.user.login;

import com.planora.backend.auth.api.dto.login.OnBoardingNextStep;

public record LoginResult(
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

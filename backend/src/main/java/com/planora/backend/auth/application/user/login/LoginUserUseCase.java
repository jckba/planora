package com.planora.backend.auth.application.user.login;

import com.planora.backend.auth.api.dto.login.OnBoardingNextStep;
import com.planora.backend.auth.security.PlanoraUserPrincipal;
import com.planora.backend.common.security.jwt.access.AccessTokenIssuer;
import com.planora.backend.common.security.jwt.access.IssuedAccessToken;
import com.planora.backend.common.security.jwt.onboarding.IssuedOnBoardingToken;
import com.planora.backend.common.security.jwt.onboarding.OnBoardingTokenIssuer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class LoginUserUseCase {

    private final AuthenticationManager authenticationManager;
    private final AccessTokenIssuer accessTokenIssuer;
    private final OnBoardingTokenIssuer onBoardingTokenIssuer;

    public LoginUserUseCase(AuthenticationManager authenticationManager, AccessTokenIssuer accessTokenIssuer, OnBoardingTokenIssuer onBoardingTokenIssuer) {
        this.authenticationManager = authenticationManager;
        this.accessTokenIssuer = accessTokenIssuer;
        this.onBoardingTokenIssuer = onBoardingTokenIssuer;
    }

    public LoginResult execute(LoginUserCommand command) {
        Authentication authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(
                command.identifier().trim(),
                command.password()
            )
        );

        if (!(authentication.getPrincipal() instanceof PlanoraUserPrincipal principal)) {
            throw new IllegalStateException(
                "Unexpected authenticated principal"
            );
        }

        LoginResult.LoginUserInfo userInfo = new LoginResult.LoginUserInfo(
            principal.getEmail(),
            principal.getFirstName(),
            principal.getLastName()
        );

        if (principal.isProfileComplete()) {
            IssuedAccessToken accessToken = accessTokenIssuer.issue(principal.getUserId());
            return new LoginResult(
                accessToken.token(),
                accessToken.tokenType(),
                accessToken.expiresIn(),
                null,
                userInfo
            );
        }

        OnBoardingNextStep nextStep = principal.isEmailVerified()
            ? OnBoardingNextStep.PROFILE_COMPLETION
            : OnBoardingNextStep.EMAIL_VERIFICATION;

        IssuedOnBoardingToken onBoardingToken = onBoardingTokenIssuer.issue(principal.getUserId());
        return new LoginResult(
            onBoardingToken.token(),
            onBoardingToken.tokenType(),
            onBoardingToken.expiresIn(),
            nextStep,
            userInfo
        );
    }
}

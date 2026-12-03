package com.planora.backend.auth.api;

import com.planora.backend.auth.api.dto.login.LoginRequest;
import com.planora.backend.auth.api.dto.login.LoginResponse;
import com.planora.backend.auth.api.dto.register.CompleteProfileRequest;
import com.planora.backend.auth.api.dto.register.UserRegistrationRequest;
import com.planora.backend.auth.application.user.create.CreateUserCommand;
import com.planora.backend.auth.application.user.login.LoginResult;
import com.planora.backend.auth.application.user.login.LoginUserCommand;
import com.planora.backend.auth.application.user.login.LoginUserUseCase;
import com.planora.backend.auth.application.user.register.CompleteProfileCommand;
import com.planora.backend.auth.application.user.register.CompleteProfileUseCase;
import com.planora.backend.auth.application.user.register.RegisterLocalUserUseCase;
import com.planora.backend.common.security.CurrentUser;
import com.planora.backend.common.security.jwt.access.AccessTokenIssuer;
import com.planora.backend.common.security.jwt.access.IssuedAccessToken;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterLocalUserUseCase registerLocalUserUseCase;
    private final CompleteProfileUseCase completeProfileUseCase;
    private final CurrentUser currentUser;
    private final AccessTokenIssuer accessTokenIssuer;
    private final LoginUserUseCase loginUserUseCase;

    public AuthController(RegisterLocalUserUseCase registerLocalUserUseCase, CompleteProfileUseCase completeProfileUseCase, CurrentUser currentUser, AccessTokenIssuer accessTokenIssuer, LoginUserUseCase loginUserUseCase) {
        this.registerLocalUserUseCase = registerLocalUserUseCase;
        this.completeProfileUseCase = completeProfileUseCase;
        this.currentUser = currentUser;
        this.accessTokenIssuer = accessTokenIssuer;
        this.loginUserUseCase = loginUserUseCase;
    }

    @GetMapping("/me")
    public Map<String, String> me() {
        return Map.of(
            "userId", currentUser.userId().toString()
        );
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
        @Valid @RequestBody UserRegistrationRequest request
    ) {
        CreateUserCommand command = new CreateUserCommand(
            request.firstName(),
            request.lastName(),
            request.email(),
            request.password()
        );

        registerLocalUserUseCase.execute(command);

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/complete-registration")
    public ResponseEntity<LoginResponse> completeRegistration(
        @Valid @RequestBody CompleteProfileRequest request
    ) {
        completeProfileUseCase.execute(
            new CompleteProfileCommand(
                request.username(),
                request.primaryCurrencyId(),
                request.firstName(),
                request.lastName()
            )
        );

        IssuedAccessToken issuedToken = accessTokenIssuer.issue(
            currentUser.userId()
        );

        return ResponseEntity.ok(
            new LoginResponse(
                issuedToken.token(),
                issuedToken.tokenType(),
                issuedToken.expiresIn(),
                null,
                null
            )
        );
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {
        LoginUserCommand command = new LoginUserCommand(
            request.identifier(),
            request.password()
        );

        LoginResult result = loginUserUseCase.execute(command);

        LoginResult.LoginUserInfo user = result.user();

        return ResponseEntity.ok(new LoginResponse(
            result.token(),
            result.tokenType(),
            result.expiresIn(),
            result.nextStep(),
            new LoginResponse.LoginUserInfo(
                user.email(),
                user.firstName(),
                user.lastName()
            )
        ));
    }
}

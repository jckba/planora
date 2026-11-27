package com.planora.backend.auth.api;

import com.planora.backend.auth.api.dto.register.UsernameSuggestionsRequest;
import com.planora.backend.auth.api.dto.register.UsernameSuggestionsResponse;
import com.planora.backend.auth.application.user.register.UsernameSuggestionsUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/username-suggestions")
public class UsernameSuggestionsController {

    private final UsernameSuggestionsUseCase usernameSuggestionsUseCase;

    public UsernameSuggestionsController(UsernameSuggestionsUseCase usernameSuggestionsUseCase) {
        this.usernameSuggestionsUseCase = usernameSuggestionsUseCase;
    }

    @PostMapping
    public ResponseEntity<UsernameSuggestionsResponse> suggest(
        @Valid @RequestBody UsernameSuggestionsRequest request
        ) {
        return ResponseEntity.ok(usernameSuggestionsUseCase.execute(
            request.firstName(),
            request.lastName()
        ));
    }
}

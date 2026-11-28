package com.planora.backend.auth.api.dto.register;

import java.util.List;

public record UsernameSuggestionsResponse(
    List<String> suggestions
) {
}

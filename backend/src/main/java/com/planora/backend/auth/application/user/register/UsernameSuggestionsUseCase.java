package com.planora.backend.auth.application.user.register;

import com.planora.backend.auth.api.dto.register.UsernameSuggestionsResponse;
import com.planora.backend.auth.repository.UserRepository;
import com.planora.backend.common.component.UsernameCandidateGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UsernameSuggestionsUseCase {

    private static final int MAX_SUGGESTIONS = 3;

    private final UserRepository userRepository;
    private final UsernameCandidateGenerator usernameCandidateGenerator;

    public UsernameSuggestionsUseCase(UserRepository userRepository, UsernameCandidateGenerator usernameCandidateGenerator) {
        this.userRepository = userRepository;
        this.usernameCandidateGenerator = usernameCandidateGenerator;
    }

    public UsernameSuggestionsResponse execute(String firstName, String lastName) {

        List<String> candidates = usernameCandidateGenerator.generate(firstName, lastName);

        if (candidates.isEmpty()) {
            return new UsernameSuggestionsResponse(List.of());
        }

        Set<String> existingUsernames = userRepository.findExistingUsernames(candidates)
            .stream()
            .map(username -> username.toLowerCase(Locale.ROOT))
            .collect(Collectors.toSet());

        List<String> suggestions = candidates.stream()
            .filter(candidate -> !existingUsernames.contains(candidate))
            .limit(MAX_SUGGESTIONS)
            .toList();

        return new UsernameSuggestionsResponse(suggestions);

    }
}

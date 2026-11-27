package com.planora.backend.common.component;


import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class UsernameCandidateGenerator {

    private static final int MIN_USERNAME_LENGTH = 5;
    private static final int MAX_USERNAME_LENGTH = 15;

    private static final Pattern VALID_USERNAME_PATTERN =
        Pattern.compile("^(?![0-9])[a-zA-Z0-9._-]{5,15}$");

    private static final int MAX_SUFFIX = 9;

    public List<String> generate(String firstName, String lastName) {

        List<String> firstNames = normalizeAndSplit(firstName);
        List<String> lastNames = normalizeAndSplit(lastName);

        if (firstNames.isEmpty() || lastNames.isEmpty()) {
            return List.of();
        }

        String first = firstNames.get(0);
        String second = firstNames.size() > 1
            ? firstNames.get(1)
            : null;

        String firstSurname = lastNames.get(0);
        String secondSurname = lastNames.size() > 1
            ? lastNames.get(1)
            : null;

        Set<String> candidates = new LinkedHashSet<>();

        // Combinaciones principales.
        addCandidate(candidates, first + firstSurname);
        addCandidate(candidates, concatenate(second, firstSurname));
        addCandidate(candidates, concatenate(first, secondSurname));
        addCandidate(candidates, concatenate(second, secondSurname));

        // Nombres individuales.
        addCandidate(candidates, first);
        addCandidate(candidates, second);

        // Inicial del primer nombre + primer apellido.
        addCandidate(candidates, first.charAt(0) + firstSurname);

        // Apellido + nombre.
        addCandidate(candidates, firstSurname + first);

        // Alternativas adicionales para conseguir variedad.
        addCandidate(candidates, concatenate(first, firstSurname, secondSurname));
        addCandidate(candidates, concatenate(first, second, firstSurname));
        addCandidate(candidates, concatenate(second, first, firstSurname));
        addCandidate(candidates, concatenate(firstSurname, second));
        addCandidate(candidates, concatenate(secondSurname, first));

        // Último recurso: variantes numéricas.
        List<String> bases = new ArrayList<>(candidates);

        for (String base : bases) {
            addNumericAlternatives(candidates, base);
        }

        return List.copyOf(candidates);
    }

    private List<String> normalizeAndSplit(String value) {

        String normalized = Normalizer
            .normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", " ")
            .trim();

        if (normalized.isEmpty()) {
            return List.of();
        }

        return Arrays.asList(normalized.split("\\s+"));
    }

    private String concatenate(String... parts) {

        if (Arrays.stream(parts).anyMatch(Objects::isNull)) {
            return null;
        }

        return String.join("", parts);
    }

    private void addCandidate(Set<String> candidates, String candidate) {

        if (candidate == null) {
            return;
        }

        if (VALID_USERNAME_PATTERN.matcher(candidate).matches()) {
            candidates.add(candidate);
        }
    }

    private void addNumericAlternatives(
        Set<String> candidates,
        String base
    ) {

        for (int suffix = 1; suffix <= MAX_SUFFIX; suffix++) {

            String suffixValue = String.valueOf(suffix);

            int availableBaseLength =
                MAX_USERNAME_LENGTH - suffixValue.length();

            int baseLength = Math.min(base.length(), availableBaseLength);

            if (baseLength < MIN_USERNAME_LENGTH) {
                continue;
            }

            String candidate =
                base.substring(0, baseLength) + suffixValue;

            addCandidate(candidates, candidate);
        }
    }
}

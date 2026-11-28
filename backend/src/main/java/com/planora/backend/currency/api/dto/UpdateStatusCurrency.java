package com.planora.backend.currency.api.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateStatusCurrency(
    @NotNull(message = "El campo active es obligatorio")
    boolean active
) {
}

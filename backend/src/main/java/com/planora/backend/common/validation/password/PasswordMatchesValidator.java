package com.planora.backend.common.validation.password;

import com.planora.backend.auth.api.dto.register.UserRegistrationRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator
    implements ConstraintValidator<PasswordMatches, UserRegistrationRequest> {

    @Override
    public boolean isValid(UserRegistrationRequest value, ConstraintValidatorContext context) {
        if (value == null
            || value.password() == null
            || value.confirmPassword() == null) {
            return true;
        }

        boolean matches = value.password().equals(value.confirmPassword());

        if (matches) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(
                context.getDefaultConstraintMessageTemplate()
            )
            .addPropertyNode("confirmPassword")
            .addConstraintViolation();

        return false;
    }
}

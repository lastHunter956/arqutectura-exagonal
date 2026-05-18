package com.rabb.clientsmanagenment.domain.valueobject;

import com.jcaa.usersmanagement.domain.exception.InvalidUserNameException;
import com.rabb.clientsmanagenment.domain.exception.InvalidClienteNameException;

import javax.naming.InvalidNameException;
import java.util.Objects;

public record ClienteName(String value) {

    private static final int MINIMUM_LENGTH = 3;

    public ClienteName {
        final String normalizedValue = Objects.requireNonNull(value, "Cliente cannot be null").trim();
        validateNotEmpty(normalizedValue);
        validateMinimumLength(normalizedValue);
        value = normalizedValue;
    }

    private static void validateNotEmpty(final String normalizedValue) {
        if (normalizedValue.isEmpty()) {
            throw InvalidClienteNameException.becauseValueIsEmpty();
        }
    }

    private static void validateMinimumLength(final String normalizedValue) {
        if (normalizedValue.length() < MINIMUM_LENGTH) {
            throw InvalidClienteNameException.becauseLengthIsTooShort(MINIMUM_LENGTH);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

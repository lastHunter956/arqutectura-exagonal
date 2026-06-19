package com.rabb.clientsmanagenment.domain.valueobject;

import com.rabb.clientsmanagenment.domain.exception.InvalidClienteCiudadException;

import java.util.Objects;

public record ClienteCiudad(String value) {

    private static final int MINIMUM_LENGTH = 3;

    public ClienteCiudad {
        final String normalizedValue = Objects.requireNonNull(value, "Cliente cannot be null").trim();
        validateNotEmpty(normalizedValue);
        validateMinimumLength(normalizedValue);
        value = normalizedValue;
    }

    private static void validateNotEmpty(final String normalizedValue) {
        if (normalizedValue.isEmpty()) {
            throw InvalidClienteCiudadException.becauseValueIsEmpty("city");
        }
    }

    private static void validateMinimumLength(final String normalizedValue) {
        if (normalizedValue.length() < MINIMUM_LENGTH) {
            throw InvalidClienteCiudadException.becauseLengthIsTooShort("city", MINIMUM_LENGTH);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

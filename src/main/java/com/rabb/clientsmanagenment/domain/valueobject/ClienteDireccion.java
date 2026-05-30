package com.rabb.clientsmanagenment.domain.valueobject;

import com.rabb.clientsmanagenment.domain.exception.InvalidClienteDireccionException;
import java.util.Objects;

public record ClienteDireccion(String calle, String barrio, String ciudad) {

    private static final int MIN_LENGTH = 3;

    public ClienteDireccion {
        calle = validateAndNormalize(calle, "calle");
        barrio = validateAndNormalize(barrio, "barrio");
        ciudad = validateAndNormalize(ciudad, "ciudad");
    }

    private static String validateAndNormalize(String value, String fieldName) {
        final String normalized = Objects.requireNonNull(value, fieldName + " cannot be null").trim();

        if (normalized.isEmpty()) {
            throw InvalidClienteDireccionException.becauseValueIsEmpty(fieldName);
        }

        if (normalized.length() < MIN_LENGTH) {
            throw InvalidClienteDireccionException.becauseLengthIsTooShort(fieldName, MIN_LENGTH);
        }

        return normalized;
    }

    @Override
    public String toString() {
        return String.format("%s, %s, %s", calle, barrio, ciudad);
    }
}
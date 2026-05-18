package com.rabb.clientsmanagenment.domain.valueobject;
import com.rabb.clientsmanagenment.domain.exception.InvalidClienteIdException;
import java.util.Objects;
import java.util.regex.Pattern;
public record ClienteId(String value) {

    public ClienteId {
        final String normalizedValue = Objects.requireNonNull(value, "ClienteId cannot be null").trim();
        validateNotEmpty(normalizedValue);
        value = normalizedValue;
    }

    private static void validateNotEmpty(final String normalizedValue) {
        if (normalizedValue.isEmpty()) {
            throw InvalidClienteIdException.becauseValueIsEmpty();
        }
    }

    @Override
    public String toString() {
        return value;
    }
}

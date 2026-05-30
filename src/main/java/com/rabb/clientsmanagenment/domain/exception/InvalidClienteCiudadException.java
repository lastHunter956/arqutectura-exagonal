package com.rabb.clientsmanagenment.domain.exception;

public final class InvalidClienteCiudadException extends DomainException {

    private static final String MESSAGE_EMPTY = "The client %s must not be empty.";
    private static final String MESSAGE_TOO_SHORT = "The client %s must have at least %d characters.";

    private InvalidClienteCiudadException(final String message) {
        super(message);
    }

    public static InvalidClienteCiudadException becauseValueIsEmpty(final String fieldName) {
        return new InvalidClienteCiudadException(String.format(MESSAGE_EMPTY, fieldName));
    }

    public static InvalidClienteCiudadException becauseLengthIsTooShort(final String fieldName, final int minimumLength) {
        return new InvalidClienteCiudadException(String.format(MESSAGE_TOO_SHORT, fieldName, minimumLength));
    }
}

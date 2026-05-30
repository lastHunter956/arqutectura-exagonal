package com.rabb.clientsmanagenment.domain.exception;

public final class InvalidClienteDireccionException extends DomainException {

    private static final String MESSAGE_EMPTY = "The client %s must not be empty.";
    private static final String MESSAGE_TOO_SHORT = "The client %s must have at least %d characters.";

    private InvalidClienteDireccionException(final String message) {
        super(message);
    }

    public static InvalidClienteDireccionException becauseValueIsEmpty(final String fieldName) {
        return new InvalidClienteDireccionException(String.format(MESSAGE_EMPTY, fieldName));
    }

    public static InvalidClienteDireccionException becauseLengthIsTooShort(final String fieldName, final int minimumLength) {
        return new InvalidClienteDireccionException(String.format(MESSAGE_TOO_SHORT, fieldName, minimumLength));
    }
}
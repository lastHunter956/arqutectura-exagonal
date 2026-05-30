package com.rabb.clientsmanagenment.domain.exception;

public final class InvalidClienteBarrioException extends DomainException {

    private static final String MESSAGE_EMPTY = "The client %s must not be empty.";
    private static final String MESSAGE_TOO_SHORT = "The client %s must have at least %d characters.";

    private InvalidClienteBarrioException(final String message) {
        super(message);
    }

    public static InvalidClienteBarrioException becauseValueIsEmpty(final String fieldName) {
        return new InvalidClienteBarrioException(String.format(MESSAGE_EMPTY, fieldName));
    }

    public static InvalidClienteBarrioException becauseLengthIsTooShort(final String fieldName, final int minimumLength) {
        return new InvalidClienteBarrioException(String.format(MESSAGE_TOO_SHORT, fieldName, minimumLength));
    }
}
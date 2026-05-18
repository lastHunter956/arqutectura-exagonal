package com.rabb.clientsmanagenment.domain.exception;
import com.rabb.clientsmanagenment.domain.exception.DomainException;

public final class InvalidClientePasswordException extends DomainException {

    private static final String MESSAGE_EMPTY = "The user password must not be empty.";
    private static final String MESSAGE_TOO_SHORT =
            "The user password must have at least %d characters.";

    private InvalidClientePasswordException(final String message) {
        super(message);
    }

    public static InvalidClientePasswordException becauseValueIsEmpty() {
        return new InvalidClientePasswordException(MESSAGE_EMPTY);
    }

    public static InvalidClientePasswordException becauseLengthIsTooShort(final int minimumLength) {
        return new InvalidClientePasswordException(String.format(MESSAGE_TOO_SHORT, minimumLength));
    }
}
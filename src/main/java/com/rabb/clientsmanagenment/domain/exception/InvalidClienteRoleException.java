package com.rabb.clientsmanagenment.domain.exception;
import com.rabb.clientsmanagenment.domain.exception.DomainException;
public final class InvalidClienteRoleException extends DomainException {

    private static final String MESSAGE_INVALID = "The cliente role '%s' is not valid.";

    private InvalidClienteRoleException(final String message) {
        super(message);
    }

    public static InvalidClienteRoleException becauseValueIsInvalid(final String role) {
        return new InvalidClienteRoleException(String.format(MESSAGE_INVALID, role));
    }
}
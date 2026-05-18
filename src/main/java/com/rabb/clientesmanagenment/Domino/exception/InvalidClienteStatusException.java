package com.rabb.clientesmanagenment.Domino.exception;

import com.jcaa.usersmanagement.domain.exception.DomainException;

public final class InvalidClienteStatusException extends DomainException {

    private static final String MESSAGE_INVALID = "The user status '%s' is not valid.";

    private InvalidClienteStatusException(final String message) {
        super(message);
    }

    public static InvalidClienteStatusException becauseValueIsInvalid(final String status) {
        return new InvalidClienteStatusException(String.format(MESSAGE_INVALID, status));
    }
}

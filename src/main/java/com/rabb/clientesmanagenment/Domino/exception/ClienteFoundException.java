package com.rabb.clientesmanagenment.Domino.exception;

import com.jcaa.usersmanagement.domain.exception.DomainException;

public final class ClienteFoundException extends DomainException {

    private static final String MESSAGE_BY_ID = "The user with id '%s' was not found.";

    private ClienteFoundException(final String message) {
        super(message);
    }

    public static ClienteFoundException becauseIdWasNotFound(final String userId) {
        return new ClienteFoundException(String.format(MESSAGE_BY_ID, userId));
    }
}
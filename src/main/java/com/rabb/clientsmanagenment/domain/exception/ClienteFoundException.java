package com.rabb.clientsmanagenment.domain.exception;

import com.rabb.clientsmanagenment.domain.exception.DomainException;

public final class ClienteFoundException extends DomainException {

    private static final String MESSAGE_BY_ID = "The client with id '%s' was not found.";

    private ClienteFoundException(final String message) {
        super(message);
    }

    public static ClienteFoundException becauseIdWasNotFound(final String userId) {
        return new ClienteFoundException(String.format(MESSAGE_BY_ID, userId));
    }
}
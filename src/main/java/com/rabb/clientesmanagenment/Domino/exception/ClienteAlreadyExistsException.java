package com.rabb.clientesmanagenment.Domino.exception;

import com.jcaa.usersmanagement.domain.exception.DomainException;

public final class ClienteAlreadyExistsException extends DomainException {

    private static final String MESSAGE_EMAIL_EXISTS = "A user with email '%s' already exists.";

    private ClienteAlreadyExistsException(final String message) {
        super(message);
    }

    public static ClienteAlreadyExistsException becauseEmailAlreadyExists(final String email) {
        return new ClienteAlreadyExistsException(String.format(MESSAGE_EMAIL_EXISTS, email));
    }
}
package com.rabb.clientsmanagenment.domain.exception;

import com.jcaa.usersmanagement.domain.exception.DomainException;

public final class InvalidCredentialsException extends DomainException {

    private static final String MESSAGE_INVALID_CREDENTIALS = "Correo o contraseña incorrectos.";
    private static final String MESSAGE_USER_NOT_ACTIVE =
            "Tu cuenta no está activa. Contacta al administrador.";

    private InvalidCredentialsException(final String message) {
        super(message);
    }

    // Al quitar las rutas largas com.rabb... evitas que los typos te rompan el código
    public static InvalidCredentialsException becauseCredentialsAreInvalid() {
        return new InvalidCredentialsException(MESSAGE_INVALID_CREDENTIALS);
    }

    public static InvalidCredentialsException becauseUserIsNotActive() {
        return new InvalidCredentialsException(MESSAGE_USER_NOT_ACTIVE);
    }
}
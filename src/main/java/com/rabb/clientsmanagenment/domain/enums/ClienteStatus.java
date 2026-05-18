package com.rabb.clientsmanagenment.domain.enums;

import com.jcaa.usersmanagement.domain.exception.InvalidUserStatusException;

public enum ClienteStatus {
    ACTIVE,
    INACTIVE,
    PENDING,
    BLOCKED;

    public static ClienteStatus fromString(final String value) {
        for (final ClienteStatus status : values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw InvalidUserStatusException.becauseValueIsInvalid(value);
    }
}

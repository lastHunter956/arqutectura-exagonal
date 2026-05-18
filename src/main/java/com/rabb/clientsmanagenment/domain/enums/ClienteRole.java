package com.rabb.clientsmanagenment.domain.enums;
import com.jcaa.usersmanagement.domain.exception.InvalidUserRoleException;

public enum ClienteRole {
    ADMIN,
    MEMBER,
    REVIEWER;

    public static ClienteRole fromString(final String value) {
        for (final ClienteRole role : values()) {
            if (role.name().equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw InvalidUserRoleException.becauseValueIsInvalid(value);
    }
}


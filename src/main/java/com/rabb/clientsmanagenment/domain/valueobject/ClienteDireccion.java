package com.rabb.clientsmanagenment.domain.valueobject;
import java.util.Objects;

public record ClienteDireccion(
        String calle,
        String barrio,
        String ciudad
) {

    private static final int MIN_LENGTH = 3;

    public ClienteDireccion {
        calle = validate(calle, "calle");
        barrio = validate(barrio, "barrio");
        ciudad = validate(ciudad, "ciudad");
    }

    private static String validate(String value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " no puede ser null");
        }

        String normalized = value.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " no puede estar vacío");
        }

        if (normalized.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(field + " debe tener al menos " + MIN_LENGTH + " caracteres");
        }

        return normalized;
    }

    @Override
    public String toString() {
        return calle + ", " + barrio + ", " + ciudad;
    }
}
package com.rabb.clientsmanagenment.domain.enums;
import com.rabb.clientsmanagenment.domain.exception.InvalidClienteRoleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ClienteRoleTest {
    // --- Happy path ---

    @Test
    @DisplayName("Deberia Devolver CLienteRole correcto para validar entrada")
    void shouldReturnCorrectClienteRoleForValidInput() {
        assertEquals(ClienteRole.ADMIN, ClienteRole.fromString("ADMIN"));
        assertEquals(ClienteRole.MEMBER, ClienteRole.fromString("MEMBER"));
        assertEquals(ClienteRole.REVIEWER, ClienteRole.fromString("REVIEWER"));
    }

    // --- Flujo con excepciones y ramas de validación ---

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\n", "\r", "\f", "\b", "INVALID_ROLE"})
    @DisplayName("Debe lanzar una excepción illegalArgumentException cuando la entrada esté vacía o sea inválida")
    void shouldThrowIllegalArgumentExceptionWhenInputIsEmptyOrInvalid(String input) {
        assertThrows(InvalidClienteRoleException.class, () -> ClienteRole.fromString(input));
    }

}

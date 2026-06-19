package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.out.GetClienteByEmailPort;
import com.rabb.clientsmanagenment.application.port.out.SaveClientePort;
import com.rabb.clientsmanagenment.application.service.dto.command.CreateClienteCommand;
import com.rabb.clientsmanagenment.domain.exception.ClienteAlreadyExistsException;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateClienteServiceTest {

    @Mock
    private SaveClientePort saveClientePort;
    @Mock
    private GetClienteByEmailPort getClienteByEmailPort;
    @Mock
    private EmailNotificationServiceCliente emailNotificationService;
    @Mock
    private Validator validator;

    @InjectMocks
    private CreateClienteService createClienteService;

    private CreateClienteCommand command;

    @BeforeEach
    void setUp() {
        command = new CreateClienteCommand(
                "123", "Juan Perez", "juan@example.com", "Pass123!", "MEMBER", "ACTIVE",
                "Calle 123", "Barrio Norte", "Bogota"
        );
    }

    @Test
    void execute_ShouldSaveAndNotify_WhenCommandIsValid() {
        // Arrange
        when(validator.validate(command)).thenReturn(Collections.emptySet());
        when(getClienteByEmailPort.getByEmail(any(ClienteEmail.class))).thenReturn(Optional.empty());
        when(saveClientePort.save(any(ClienteModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ClienteModel result = createClienteService.execute(command);

        // Assert
        assertNotNull(result);
        assertEquals(command.id(), result.getId().value());
        assertEquals(command.email(), result.getEmail().value());
        verify(saveClientePort).save(any(ClienteModel.class));
        verify(emailNotificationService).notifyClienteCreated(any(ClienteModel.class), eq(command.password()));
    }

    @Test
    void execute_ShouldThrowException_WhenEmailAlreadyExists() {
        // Arrange
        when(validator.validate(command)).thenReturn(Collections.emptySet());
        when(getClienteByEmailPort.getByEmail(any(ClienteEmail.class))).thenReturn(Optional.of(mock(ClienteModel.class)));

        // Act & Assert
        assertThrows(ClienteAlreadyExistsException.class, () -> createClienteService.execute(command));
        verify(saveClientePort, never()).save(any());
    }
}

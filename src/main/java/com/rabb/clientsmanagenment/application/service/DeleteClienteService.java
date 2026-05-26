package com.rabb.clientsmanagenment.application.service;
import com.jcaa.usersmanagement.domain.exception.UserNotFoundException;
import com.rabb.clientsmanagenment.application.port.in.DeleteClienteUseCase;
import com.rabb.clientsmanagenment.application.port.out.DeleteClientePort;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByIdPort;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import com.rabb.clientsmanagenment.application.service.mapper.ClienteApplicationMapper;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class DeleteClienteService implements DeleteClienteUseCase {

    private final DeleteClientePort deleteClientePort;
    private final GetClienteByIdPort getClienteByIdPort;
    private final Validator validator;

    @Override
    public void execute(final DeleteClienteCommand command) {
        validateCommand(command);

        // Asegúrate de que ClienteApplicationMapper esté importado correctamente
        final ClienteId clienteId = ClienteApplicationMapper.fromDeleteCommandToClienteId(command);

        ensureClienteExists(clienteId);
        deleteClientePort.delete(clienteId);
    }

    private void validateCommand(final DeleteClienteCommand command) {
        final Set<ConstraintViolation<DeleteClienteCommand>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    // Corregido el nombre del método y el parámetro 'ClienteId' a 'clienteId'
    private void ensureClienteExists(final ClienteId clienteId) {
        getClienteByIdPort
                .getById(clienteId) // Ahora coincide con el parámetro de arriba
                .orElseThrow(() -> UserNotFoundException.becauseIdWasNotFound(clienteId.value()));
    }
}

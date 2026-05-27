package com.rabb.clientsmanagenment.application.service;
import com.rabb.clientsmanagenment.application.port.in.DeleteClienteUseCase;
import com.rabb.clientsmanagenment.application.port.out.DeleteClientePort;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByIdPort;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import com.rabb.clientsmanagenment.application.service.mapper.ClienteApplicationMapper;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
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

    private void ensureClienteExists(final ClienteId clienteId) {
        getClienteByIdPort
                .getById(clienteId)
                .orElseThrow(() -> ClienteNotFoundException.becauseIdWasNotFound(clienteId.value()));
    }
}

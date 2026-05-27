package com.rabb.clientsmanagenment.application.service;
import com.rabb.clientsmanagenment.application.service.dto.command.UpdateClienteCommand;
import com.rabb.clientsmanagenment.application.port.in.UpdateClienteUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByEmailPort;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByIdPort;
import com.rabb.clientsmanagenment.application.port.out.UpdateClientePort;
import com.rabb.clientsmanagenment.application.service.mapper.ClienteApplicationMapper;
import com.rabb.clientsmanagenment.domain.exception.ClienteAlreadyExistsException;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class UpdateClienteService implements UpdateClienteUseCase {

    private final UpdateClientePort updateClientePort;
    private final GetClienteByIdPort getClienteByIdPort;
    private final GetClienteByEmailPort getClienteByEmailPort;
    private final EmailNotificationServiceCliente emailNotificationService;
    private final Validator validator;

    @Override
    public ClienteModel execute(final UpdateClienteCommand command) {
        validateCommand(command);

        final ClienteId clienteId = new ClienteId(command.id());
        final ClienteModel current = findExistingUserOrFail(clienteId);
        final ClienteEmail newEmail = new ClienteEmail(command.email());

        ensureEmailIsNotTakenByAnotherCliente(newEmail, clienteId);

        final ClienteModel clienteToUpdate = ClienteApplicationMapper.fromUpdateCommandToModel(command);
        final ClienteModel updatedCliente = updateClientePort.update(clienteToUpdate);

        emailNotificationService.notifyClienteUpdated(updatedCliente);

        return updatedCliente;
    }

    private void validateCommand(final UpdateClienteCommand command) {
        final Set<ConstraintViolation<UpdateClienteCommand>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private ClienteModel findExistingUserOrFail(final ClienteId clienteId) {
        return getClienteByIdPort
                .getById(clienteId)
                .orElseThrow(() -> ClienteNotFoundException.becauseIdWasNotFound(clienteId.value()));
    }

    private void ensureEmailIsNotTakenByAnotherCliente(final ClienteEmail newEmail, final ClienteId ownerId) {
        getClienteByEmailPort
                .getByEmail(newEmail)
                .ifPresent(
                        found -> {
                            if (!found.getId().equals(ownerId)) {
                                throw ClienteAlreadyExistsException.becauseEmailAlreadyExists(newEmail.value());
                            }
                        });
    }
}
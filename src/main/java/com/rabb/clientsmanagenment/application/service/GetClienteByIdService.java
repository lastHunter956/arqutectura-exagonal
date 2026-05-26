package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClienteByIdUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByIdPort;
import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.application.service.mapper.ClienteApplicationMapper;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class GetClienteByIdService implements GetClienteByIdUseCase {
    private final GetClienteByIdPort getClienteByIdPort;
    private final Validator validator;
    @Override
    public ClienteModel execute(final GetClienteByIdQuery query) {
        validateQuery(query);

        final ClienteId clienteId = ClienteApplicationMapper.fromGetClienteByIdQueryToClienteId(query);
        return getClienteByIdPort
                .getById(clienteId)
                .orElseThrow(() -> ClienteNotFoundException.becauseIdWasNotFound(clienteId.value()));
    }
    private void validateQuery(final GetClienteByIdQuery query) {
        final Set<ConstraintViolation<GetClienteByIdQuery>> violations = validator.validate(query);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}

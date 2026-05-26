package com.rabb.clientsmanagenment.application.service;
import com.rabb.clientsmanagenment.domain.exception.InvalidCredentialsException;
import com.rabb.clientsmanagenment.application.port.in.LoginUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClienteByEmailPort;
import com.rabb.clientsmanagenment.application.service.dto.command.LoginCommand;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;

public class LoginService implements LoginUseCase {

    private final GetClienteByEmailPort getClienteByEmailPort;
    private final Validator validator;
    public LoginService(GetClienteByEmailPort getClienteByEmailPort, Validator validator) {
        this.getClienteByEmailPort = getClienteByEmailPort;
        this.validator = validator;
    }

    @Override
    public ClienteModel execute(final LoginCommand command) {
        validateCommand(command);

        final ClienteEmail email = new ClienteEmail(command.email());

        final ClienteModel cliente = findClienteOrFailWithInvalidCredentials(email);
        ensureClienteIsActiveOrFail(cliente);

        return cliente;
    }

    private void validateCommand(final LoginCommand command) {
        final Set<ConstraintViolation<LoginCommand>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private ClienteModel findClienteOrFailWithInvalidCredentials(final ClienteEmail email) {
        return getClienteByEmailPort
                .getByEmail(email)
                .orElseThrow(InvalidCredentialsException::becauseCredentialsAreInvalid);
    }

    private static void ensureClienteIsActiveOrFail(final ClienteModel cliente) {
        if (cliente.getStatus() != ClienteStatus.ACTIVE) {
            throw InvalidCredentialsException.becauseUserIsNotActive();
        }
    }
}

package com.rabb.clientsmanagenment.application.port.in;
import com.jcaa.usersmanagement.application.service.dto.command.CreateUserCommand;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
public interface CreateClienteUseCase {
    ClienteModel execute(@NotNull @Valid CreateUserCommand command);
}

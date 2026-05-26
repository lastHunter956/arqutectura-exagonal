package com.rabb.clientsmanagenment.application.port.in;
import com.rabb.clientsmanagenment.application.service.dto.command.CreateClienteCommand;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
public interface CreateClienteUseCase {
    ClienteModel execute(@NotNull @Valid CreateClienteCommand command);
}

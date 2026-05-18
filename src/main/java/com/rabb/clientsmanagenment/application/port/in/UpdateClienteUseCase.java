package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.application.service.dto.command.UpdateClienteCommand;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
public interface UpdateClienteUseCase {
    ClienteModel execute(@NotNull @Valid UpdateClienteCommand command);
}

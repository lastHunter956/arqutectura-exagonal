package com.rabb.clientsmanagenment.application.port.in;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface DeleteClienteUseCase {
    void execute(@NotNull @Valid DeleteClienteCommand command);
}
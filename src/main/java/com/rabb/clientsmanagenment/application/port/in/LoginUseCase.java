package com.rabb.clientsmanagenment.application.port.in;
import com.rabb.clientsmanagenment.application.service.dto.command.LoginCommand;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface LoginUseCase {
    ClienteModel execute(@NotNull @Valid LoginCommand command);
}

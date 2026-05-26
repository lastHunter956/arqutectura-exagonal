package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
public interface GetClienteByIdUseCase {
    ClienteModel execute(@NotNull @Valid final GetClienteByIdQuery query);
}

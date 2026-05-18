package com.rabb.clientsmanagenment.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.GetUserByIdQuery;
import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface GetClienteByIdUseCase {
    ClienteModel execute(@NotNull @Valid GetUserByIdQuery query);
}

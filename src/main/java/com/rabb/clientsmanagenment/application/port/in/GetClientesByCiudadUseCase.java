package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

import java.util.List;

public interface GetClientesByCiudadUseCase {
    List<ClienteModel> execute(String ciudad);
}

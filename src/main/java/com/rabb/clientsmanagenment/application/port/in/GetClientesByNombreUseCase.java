package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

import java.util.List;

public interface GetClientesByNombreUseCase {
    List<ClienteModel> execute(String nombre);
}

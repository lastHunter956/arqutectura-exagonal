package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

import java.util.List;

public interface GetClientesByCalleAndCiudadUseCase {
    List<ClienteModel> execute(String calle, String ciudad);
}

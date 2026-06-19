package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByCiudadUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByCiudadPort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetClientesByCiudadService implements GetClientesByCiudadUseCase {
    private final GetClientesByCiudadPort getClientesByCiudadPort;

    @Override
    public List<ClienteModel> execute(final String ciudad) {
        return getClientesByCiudadPort.getByCiudad(ciudad);
    }
}

package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByNombreUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByNombrePort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetClientesByNombreService implements GetClientesByNombreUseCase {
    private final GetClientesByNombrePort getClientesByNombrePort;

    @Override
    public List<ClienteModel> execute(final String nombre) {
        return getClientesByNombrePort.getByNombre(nombre);
    }
}

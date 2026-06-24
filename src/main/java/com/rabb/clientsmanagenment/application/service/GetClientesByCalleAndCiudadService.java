package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByCalleAndCiudadUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByCalleAndCiudadPort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class GetClientesByCalleAndCiudadService implements GetClientesByCalleAndCiudadUseCase {
    private final GetClientesByCalleAndCiudadPort getClientesByCalleAndCiudadPort;

    @Override
    public List<ClienteModel> execute(final String calle, final String ciudad) {
        return getClientesByCalleAndCiudadPort.getByCalleAndCiudad(calle, ciudad);
    }
}

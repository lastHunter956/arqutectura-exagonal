package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllClienteUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllClientePort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetAllClientesService implements GetAllClienteUseCase {
    private final GetAllClientePort getAllClientePort;

    @Override
    public List<ClienteModel> execute() {
        return getAllClientePort.getAll();
    }
}

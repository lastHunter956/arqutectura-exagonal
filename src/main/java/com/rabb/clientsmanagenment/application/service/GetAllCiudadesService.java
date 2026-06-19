package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllCiudadesUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllCiudadesPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetAllCiudadesService implements GetAllCiudadesUseCase {
    private final GetAllCiudadesPort getAllCiudadesPort;

    @Override
    public List<String> execute() {
        return getAllCiudadesPort.getAllCiudades();
    }
}

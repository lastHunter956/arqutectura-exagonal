package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllNombresUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllNombresPort;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetAllNombresService implements GetAllNombresUseCase {
    private final GetAllNombresPort getAllNombresPort;

    @Override
    public List<String> execute() {
        return getAllNombresPort.getAllNombres();
    }
}

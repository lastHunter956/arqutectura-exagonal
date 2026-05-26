package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
public interface SaveClientePort {
    ClienteModel save(ClienteModel cliente);
}
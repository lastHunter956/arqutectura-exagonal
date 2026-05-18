package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

public interface UpdateClientePort {
    ClienteModel update(ClienteModel user);
}
package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;

public interface DeleteClientePort {
    void delete(ClienteId clienteId);
}
package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;

import java.util.Optional;
public interface GetClienteByEmailPort {
    Optional<ClienteModel> getByEmail(ClienteEmail email);
}
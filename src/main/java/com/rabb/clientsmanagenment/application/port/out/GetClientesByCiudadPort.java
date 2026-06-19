package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

import java.util.List;

public interface GetClientesByCiudadPort {
    List<ClienteModel> getByCiudad(String ciudad);
}

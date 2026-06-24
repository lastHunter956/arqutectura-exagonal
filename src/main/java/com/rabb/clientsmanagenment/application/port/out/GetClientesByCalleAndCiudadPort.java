package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;

import java.util.List;

public interface GetClientesByCalleAndCiudadPort {
    List<ClienteModel> getByCalleAndCiudad(String calle, String ciudad);
}

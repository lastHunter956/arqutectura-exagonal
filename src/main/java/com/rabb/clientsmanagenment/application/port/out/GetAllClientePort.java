package com.rabb.clientsmanagenment.application.port.out;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;
public interface GetAllClientePort {
    List<ClienteModel> getAll();
}

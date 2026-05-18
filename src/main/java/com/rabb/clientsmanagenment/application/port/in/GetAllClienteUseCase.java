package com.rabb.clientsmanagenment.application.port.in;
import com.rabb.clientsmanagenment.application.port.in.GetAllClienteUseCase;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;
public interface GetAllClienteUseCase {
    List<ClienteModel> execute();
}
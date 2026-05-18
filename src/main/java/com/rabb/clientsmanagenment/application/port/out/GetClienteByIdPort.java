package  com.rabb.clientsmanagenment.application.port.out;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;

import java.util.Optional;

public interface GetClienteByIdPort {
    Optional<ClienteModel> getById(ClienteId clienteId);
}
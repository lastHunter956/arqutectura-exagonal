package com.rabb.clientsmanagenment.application.service.mapper;
import com.rabb.clientsmanagenment.application.service.dto.command.CreateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.UpdateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteName;
import lombok.experimental.UtilityClass;
@UtilityClass
public class ClienteApplicationMapper {
    public ClienteModel fromCreateCommandToModel(final CreateClienteCommand command) {
        return ClienteModel.create(
                new ClienteId(command.id()),
                new ClienteName(command.name()),
                new ClienteEmail(command.email()),
                ClienteRole.fromString(command.role())
        );
    }
    public ClienteModel fromUpdateCommandToModel(final UpdateClienteCommand command) {
        return ClienteModel.create(
                new ClienteId(command.id()),
                new ClienteName(command.name()),
                new ClienteEmail(command.email()),
                ClienteRole.fromString(command.role()),
                ClienteStatus.fromString(command.status())
        );
    }
    public ClienteId fromGetUserByIdQueryToClienteId(final GetClienteByIdQuery query) {
        return new ClienteId(query.id());
    }
    public ClienteId fromDeleteCommandToClienteId(final DeleteClienteCommand command) {
        // Corregido pequeño error de tipeo en el parámetro (decía command y retornaba query.id)
        return new ClienteId(command.id());
    }
}
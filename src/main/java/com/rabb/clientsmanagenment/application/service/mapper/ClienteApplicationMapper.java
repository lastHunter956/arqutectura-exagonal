package com.rabb.clientsmanagenment.application.service.mapper;

import com.rabb.clientsmanagenment.application.service.dto.command.CreateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.UpdateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.*;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ClienteApplicationMapper {

    public ClienteModel fromCreateCommandToModel(final CreateClienteCommand command) {
        return ClienteModel.create(
                new ClienteId(command.id()),
                new ClienteName(command.name()),
                new ClienteEmail(command.email()),
                ClientePassword.fromPlainText(command.password()),
                ClienteRole.fromString(command.role()),
                ClienteStatus.fromString(command.status()),
                command.calle() != null ? new ClienteCalle(command.calle()) : null,
                command.barrio() != null ? new ClienteBarrio(command.barrio()) : null,
                command.ciudad() != null ? new ClienteCiudad(command.ciudad()) : null
        );
    }

    public ClienteModel fromUpdateCommandToModel(final UpdateClienteCommand command, final String currentPassword) {
        final ClientePassword password = command.password() != null 
                ? ClientePassword.fromPlainText(command.password()) 
                : ClientePassword.fromHash(currentPassword);
                
        return ClienteModel.create(
                new ClienteId(command.id()),
                new ClienteName(command.name()),
                new ClienteEmail(command.email()),
                password,
                ClienteRole.fromString(command.role()),
                ClienteStatus.fromString(command.status()),
                command.calle() != null ? new ClienteCalle(command.calle()) : null,
                command.barrio() != null ? new ClienteBarrio(command.barrio()) : null,
                command.ciudad() != null ? new ClienteCiudad(command.ciudad()) : null
        );
    }

    public ClienteId fromGetClienteByIdQueryToClienteId(final GetClienteByIdQuery query) {
        return new ClienteId(query.id());
    }

    public ClienteId fromDeleteCommandToClienteId(final DeleteClienteCommand command) {
        return new ClienteId(command.id());
    }
}

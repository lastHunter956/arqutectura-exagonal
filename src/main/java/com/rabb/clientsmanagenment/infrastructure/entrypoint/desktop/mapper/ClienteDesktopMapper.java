package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.mapper;

import com.rabb.clientsmanagenment.application.service.dto.command.CreateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.DeleteClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.LoginCommand;
import com.rabb.clientsmanagenment.application.service.dto.command.UpdateClienteCommand;
import com.rabb.clientsmanagenment.application.service.dto.query.GetClienteByIdQuery;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.CreateClienteRequest;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.LoginRequest;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.UpdateClienteRequest;

import java.util.List;

public final class ClienteDesktopMapper {

    private ClienteDesktopMapper() {}

    public static CreateClienteCommand toCreateCommand(final CreateClienteRequest request) {
        return new CreateClienteCommand(
                request.id(),
                request.name(),
                request.email(),
                request.password(),
                request.role(),
                request.status(),
                request.calle(),
                request.barrio(),
                request.ciudad() );
    }

    public static UpdateClienteCommand toUpdateCommand(final UpdateClienteRequest request) {
        return new UpdateClienteCommand(
                request.id(),
                request.name(),
                request.email(),
                request.password(),
                request.role(),
                request.status(),
                request.calle(),
                request.barrio(),
                request.ciudad());
    }

    public static DeleteClienteCommand toDeleteCommand(final String id) {
        return new DeleteClienteCommand(id);
    }

    public static GetClienteByIdQuery toGetByIdQuery(final String id) {
        return new GetClienteByIdQuery(id);
    }

    public static LoginCommand toLoginCommand(final LoginRequest request) {
        return new LoginCommand(request.email(), request.password());
    }

    public static ClienteResponse toResponse(final ClienteModel cliente) {
        return new ClienteResponse(
                cliente.getId().value(),
                cliente.getName().value(),
                cliente.getEmail().value(),
                cliente.getRole().name(),
                cliente.getStatus().name(),
                cliente.getCalle() != null ? cliente.getCalle().value() : null,
                cliente.getBarrio() != null ? cliente.getBarrio().value() : null,
                cliente.getCiudad() != null ? cliente.getCiudad().value() : null
        );
    }

    public static List<ClienteResponse> toResponseList(final List<ClienteModel> clientes) {
        return clientes.stream().map(ClienteDesktopMapper::toResponse).toList();
    }
}
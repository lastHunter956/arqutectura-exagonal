package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.mapper;

import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.*;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.dto.ClientePersistenceDto;
import lombok.experimental.UtilityClass;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class ClientePersistenceMapper {

    public ClientePersistenceDto fromModelToDto(final ClienteModel cliente) {
        return new ClientePersistenceDto(
                cliente.getId().value(),
                cliente.getName().value(),
                cliente.getEmail().value(),
                cliente.getPassword().value(),
                cliente.getRole().name(),
                cliente.getStatus().name(),
                cliente.getCalle() != null ? cliente.getCalle().value() : null,
                cliente.getBarrio() != null ? cliente.getBarrio().value() : null,
                cliente.getCiudad() != null ? cliente.getCiudad().value() : null
        );
    }

    public ClienteModel fromResultSetToModel(final ResultSet rs) throws SQLException {
        return ClienteModel.create(
                new ClienteId(rs.getString("id")),
                new ClienteName(rs.getString("name")),
                new ClienteEmail(rs.getString("email")),
                new ClientePassword(rs.getString("password")),
                ClienteRole.fromString(rs.getString("role")),
                ClienteStatus.fromString(rs.getString("status")),
                rs.getString("calle") != null ? new ClienteCalle(rs.getString("calle")) : null,
                rs.getString("barrio") != null ? new ClienteBarrio(rs.getString("barrio")) : null,
                rs.getString("ciudad") != null ? new ClienteCiudad(rs.getString("ciudad")) : null
        );
    }

    public List<ClienteModel> fromResultSetToModelList(final ResultSet resultSet) throws SQLException {
        final List<ClienteModel> clientes = new ArrayList<>();
        while (resultSet.next()) {
            clientes.add(fromResultSetToModel(resultSet));
        }
        return clientes;
    }
}

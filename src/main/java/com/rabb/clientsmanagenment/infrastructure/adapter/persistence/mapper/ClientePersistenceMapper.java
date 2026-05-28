package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.mapper;

import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteName;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.dto.ClientePersistenceDto;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.entity.ClienteEntity;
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
                cliente.getPassword(),
                cliente.getRole().name(),
                cliente.getStatus().name(),
                null,
                null);
    }

    public ClienteEntity fromResultSetToEntity(final ResultSet resultSet) throws SQLException {
        return new ClienteEntity(
                resultSet.getString("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("password"),
                resultSet.getString("role"),
                resultSet.getString("status"),
                resultSet.getString("created_at"),
                resultSet.getString("updated_at"));
    }

    public ClienteModel fromEntityToModel(final ClienteEntity entity) {
        return ClienteModel.create(
                new ClienteId(entity.id()),
                new ClienteName(entity.name()),
                new ClienteEmail(entity.email()),
                entity.password(),
                ClienteRole.fromString(entity.role()),
                ClienteStatus.fromString(entity.status()));
    }

    public ClienteModel fromResultSetToModel(final ResultSet resultSet) throws SQLException {
        return fromEntityToModel(fromResultSetToEntity(resultSet));
    }

    public List<ClienteModel> fromResultSetToModelList(final ResultSet resultSet) throws SQLException {
        final List<ClienteModel> clientes = new ArrayList<>();
        while (resultSet.next()) {
            clientes.add(fromResultSetToModel(resultSet));
        }
        return clientes;
    }
}
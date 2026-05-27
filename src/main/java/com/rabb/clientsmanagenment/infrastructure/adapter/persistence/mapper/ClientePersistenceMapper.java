package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.mapper;

import com.jcaa.usersmanagement.domain.enums.UserRole;
import com.jcaa.usersmanagement.domain.enums.UserStatus;
import com.jcaa.usersmanagement.domain.valueobject.UserEmail;
import com.jcaa.usersmanagement.domain.valueobject.UserId;
import com.jcaa.usersmanagement.domain.valueobject.UserName;
import com.jcaa.usersmanagement.domain.valueobject.UserPassword;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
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
        cliente.getPassword().value(),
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
    return new ClienteModel(
        new UserId(entity.id()),
        new UserName(entity.name()),
        new UserEmail(entity.email()),
        UserPassword.fromHash(entity.password()),
        UserRole.fromString(entity.role()),
        UserStatus.fromString(entity.status()));
  }

  public ClienteModel fromResultSetToModel(final ResultSet resultSet) throws SQLException {
    return fromEntityToModel(fromResultSetToEntity(resultSet));
  }

  public List<ClienteModel> fromResultSetToModelList(final ResultSet resultSet) throws SQLException {
    final List<ClienteModel> users = new ArrayList<>();
    while (resultSet.next()) {
      users.add(fromResultSetToModel(resultSet));
    }
    return users;
  }
}
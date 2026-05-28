package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.repository;

import com.rabb.clientsmanagenment.application.port.out.*;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.exception.PersistenceException;

import com.rabb.clientsmanagenment.application.port.out.*;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.dto.ClientePersistenceDto;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.mapper.ClientePersistenceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Log
@RequiredArgsConstructor
public final class ClienteRepositoryPostgreSQL
    implements SaveClientePort,
        UpdateClientePort,
        GetClienteByIdPort,
        GetClienteByEmailPort,
        GetAllClientePort,
        DeleteClientePort {

  private static final String SQL_INSERT =
      "INSERT INTO clientes "
      + "(id, name, email, password, role, status, created_at, updated_at) "
      + "VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())";

  private static final String SQL_UPDATE =
      "UPDATE clientes SET name = ?, email = ?, password = ?, role = ?, status = ?, updated_at = NOW() "
      + "WHERE id = ?";

  private static final String SQL_SELECT_BY_ID =
      "SELECT id, name, email, password, role, status, created_at, updated_at "
      + "FROM clientes "
      + "WHERE id = ? LIMIT 1";

  private static final String SQL_SELECT_BY_EMAIL =
      "SELECT id, name, email, password, role, status, created_at, updated_at "
      + "FROM clientes "
      + "WHERE email = ? LIMIT 1";

  private static final String SQL_SELECT_ALL =
      "SELECT id, name, email, password, role, status, created_at, updated_at "
      + "FROM clientes "
      + "ORDER BY name ASC";

  private static final String SQL_DELETE =
        "DELETE FROM clientes "
        + "WHERE id = ?";

  private final Connection connection;

  @Override
  public ClienteModel save(final ClienteModel cliente) {
    final ClientePersistenceDto dto = ClientePersistenceMapper.fromModelToDto(cliente);
    executeSave(dto);
    return findByIdOrFail(cliente.getId());
  }

  @Override
  public ClienteModel update(final ClienteModel cliente) {
    final ClientePersistenceDto dto = ClientePersistenceMapper.fromModelToDto(cliente);
    executeUpdate(dto);
    return findByIdOrFail(cliente.getId());
  }

  @Override
  public Optional<ClienteModel> getById(final ClienteId clienteId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
      statement.setString(1, clienteId.value());
      final ResultSet resultSet = statement.executeQuery();
      if (!resultSet.next()) {
        return Optional.empty();
      }
      return Optional.of(ClientePersistenceMapper.fromResultSetToModel(resultSet));
    } catch (final SQLException exception) {
      throw PersistenceException.becauseFindByIdFailed(clienteId.value(), exception);
    }
  }

  @Override
  public Optional<ClienteModel> getByEmail(final ClienteEmail email) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_EMAIL)) {
      statement.setString(1, email.value());
      final ResultSet resultSet = statement.executeQuery();
      if (!resultSet.next()) {
        return Optional.empty();
      }
      return Optional.of(ClientePersistenceMapper.fromResultSetToModel(resultSet));
    } catch (final SQLException exception) {
      throw PersistenceException.becauseFindByEmailFailed(email.value(), exception);
    }
  }

  @Override
  public List<ClienteModel> getAll() {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_SELECT_ALL)) {
      final ResultSet resultSet = statement.executeQuery();
      return ClientePersistenceMapper.fromResultSetToModelList(resultSet);
    } catch (final SQLException exception) {
      throw PersistenceException.becauseFindAllFailed(exception);
    }
  }

  @Override
  public void delete(final ClienteId clienteId) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
      statement.setString(1, clienteId.value());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseDeleteFailed(clienteId.value(), exception);
    }
  }

  private void executeSave(final ClientePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
      statement.setString(1, dto.id());
      statement.setString(2, dto.name());
      statement.setString(3, dto.email());
      statement.setString(4, dto.password());
      statement.setString(5, dto.role());
      statement.setString(6, dto.status());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseSaveFailed(dto.id(), exception);
    }
  }

  private void executeUpdate(final ClientePersistenceDto dto) {
    try (final PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {
      statement.setString(1, dto.name());
      statement.setString(2, dto.email());
      statement.setString(3, dto.password());
      statement.setString(4, dto.role());
      statement.setString(5, dto.status());
      statement.setString(6, dto.id());
      statement.executeUpdate();
    } catch (final SQLException exception) {
      throw PersistenceException.becauseUpdateFailed(dto.id(), exception);
    }
  }

  private ClienteModel findByIdOrFail(final ClienteId clienteId) {
    return getById(clienteId)
        .orElseThrow(() -> ClienteNotFoundException.becauseIdWasNotFound(clienteId.value()));
  }
}

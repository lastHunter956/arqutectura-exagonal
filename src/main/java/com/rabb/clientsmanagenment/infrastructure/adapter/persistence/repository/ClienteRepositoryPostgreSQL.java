package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.repository;

import com.rabb.clientsmanagenment.application.port.out.*;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.dto.ClientePersistenceDto;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.exception.PersistenceException;
import com.rabb.clientsmanagenment.infrastructure.adapter.persistence.mapper.ClientePersistenceMapper;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Log
@RequiredArgsConstructor
public final class ClienteRepositoryPostgreSQL implements
        SaveClientePort,
        UpdateClientePort,
        GetClienteByIdPort,
        GetClienteByEmailPort,
        GetAllClientePort,
        DeleteClientePort,
        GetAllCiudadesPort,
        GetClientesByCiudadPort,
        GetAllNombresPort,
        GetClientesByNombrePort,
        GetAllCallesByCiudadPort,
        GetClientesByCalleAndCiudadPort {

    private static final String SQL_INSERT =
            "INSERT INTO clientes (id, name, email, password, role, status, calle, barrio, ciudad, created_at, updated_at) " +
                    "VALUES (?, ?, ?, ?, ?::cliente_role, ?::cliente_status, ?, ?, ?, NOW(), NOW())";

    private static final String SQL_UPDATE =
            "UPDATE clientes SET name=?, email=?, password=?, role=?::cliente_role, status=?::cliente_status, calle=?, barrio=?, ciudad=?, updated_at=NOW() " +
                    "WHERE id=?";

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes WHERE id = ? LIMIT 1";

    private static final String SQL_SELECT_BY_EMAIL =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes WHERE email = ? LIMIT 1";

    private static final String SQL_SELECT_ALL =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes ORDER BY name ASC";

    private static final String SQL_DELETE =
            "DELETE FROM clientes WHERE id = ?";

    private static final String SQL_SELECT_DISTINCT_CIUDADES =
            "SELECT DISTINCT ciudad FROM clientes WHERE ciudad IS NOT NULL ORDER BY ciudad ASC";

    private static final String SQL_SELECT_BY_CIUDAD =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes WHERE LOWER(ciudad) = LOWER(?) ORDER BY name ASC";

    private static final String SQL_SELECT_DISTINCT_NOMBRES =
            "SELECT DISTINCT name FROM clientes WHERE name IS NOT NULL ORDER BY name ASC";

    private static final String SQL_SELECT_BY_NOMBRE =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes WHERE LOWER(name) = LOWER(?) ORDER BY name ASC";

    private static final String SQL_SELECT_DISTINCT_CALLES_BY_CIUDAD =
            "SELECT DISTINCT calle FROM clientes WHERE calle IS NOT NULL AND LOWER(ciudad) = LOWER(?) ORDER BY calle ASC";

    private static final String SQL_SELECT_BY_CALLE_AND_CIUDAD =
            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                    "FROM clientes WHERE LOWER(calle) = LOWER(?) AND LOWER(ciudad) = LOWER(?) ORDER BY name ASC";

    private final Connection connection;

    @Override
    public ClienteModel save(ClienteModel cliente) {
        ClientePersistenceDto dto = ClientePersistenceMapper.fromModelToDto(cliente);
        executeSave(dto);
        return findByIdOrFail(cliente.getId());
    }

    @Override
    public ClienteModel update(ClienteModel cliente) {
        ClientePersistenceDto dto = ClientePersistenceMapper.fromModelToDto(cliente);
        executeUpdate(dto);
        return findByIdOrFail(cliente.getId());
    }

    @Override
    public Optional<ClienteModel> getById(ClienteId clienteId) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_ID)) {
            statement.setString(1, clienteId.value());
            ResultSet rs = statement.executeQuery();
            if (!rs.next()) return Optional.empty();
            return Optional.of(ClientePersistenceMapper.fromResultSetToModel(rs));
        } catch (SQLException e) {
            throw PersistenceException.becauseFindByIdFailed(clienteId.value(), e);
        }
    }

    @Override
    public Optional<ClienteModel> getByEmail(ClienteEmail email) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_EMAIL)) {
            statement.setString(1, email.value());
            ResultSet rs = statement.executeQuery();
            if (!rs.next()) return Optional.empty();
            return Optional.of(ClientePersistenceMapper.fromResultSetToModel(rs));
        } catch (SQLException e) {
            throw PersistenceException.becauseFindByEmailFailed(email.value(), e);
        }
    }

    @Override
    public List<ClienteModel> getAll() {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_ALL)) {
            ResultSet rs = statement.executeQuery();
            return ClientePersistenceMapper.fromResultSetToModelList(rs);
        } catch (SQLException e) {
            throw PersistenceException.becauseFindAllFailed(e);
        }
    }

    @Override
    public void delete(ClienteId clienteId) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {
            statement.setString(1, clienteId.value());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw PersistenceException.becauseDeleteFailed(clienteId.value(), e);
        }
    }

    @Override
    public List<String> getAllCiudades() {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_CIUDADES)) {
            ResultSet rs = statement.executeQuery();
            List<String> ciudades = new ArrayList<>();
            while (rs.next()) {
                ciudades.add(rs.getString("ciudad"));
            }
            return ciudades;
        } catch (SQLException e) {
            throw PersistenceException.becauseFindAllCiudadesFailed(e);
        }
    }

    @Override
    public List<ClienteModel> getByCiudad(String ciudad) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_CIUDAD)) {
            statement.setString(1, ciudad);
            ResultSet rs = statement.executeQuery();
            return ClientePersistenceMapper.fromResultSetToModelList(rs);
        } catch (SQLException e) {
            throw PersistenceException.becauseFindByCiudadFailed(ciudad, e);
        }
    }

    @Override
    public List<String> getAllNombres() {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_NOMBRES)) {
            ResultSet rs = statement.executeQuery();
            List<String> nombres = new ArrayList<>();
            while (rs.next()) {
                nombres.add(rs.getString("name"));
            }
            return nombres;
        } catch (SQLException e) {
            throw PersistenceException.becauseFindAllNombresFailed(e);
        }
    }

    @Override
    public List<ClienteModel> getByNombre(String nombre) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_NOMBRE)) {
            statement.setString(1, nombre);
            ResultSet rs = statement.executeQuery();
            return ClientePersistenceMapper.fromResultSetToModelList(rs);
        } catch (SQLException e) {
            throw PersistenceException.becauseFindByNombreFailed(nombre, e);
        }
    }

    @Override
    public List<String> getAllCallesByCiudad(String ciudad) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_CALLES_BY_CIUDAD)) {
            statement.setString(1, ciudad);
            ResultSet rs = statement.executeQuery();
            List<String> calles = new ArrayList<>();
            while (rs.next()) {
                calles.add(rs.getString("calle"));
            }
            return calles;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find calles by ciudad: " + ciudad, e);
        }
    }

    @Override
    public List<ClienteModel> getByCalleAndCiudad(String calle, String ciudad) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_CALLE_AND_CIUDAD)) {
            statement.setString(1, calle);
            statement.setString(2, ciudad);
            ResultSet rs = statement.executeQuery();
            return ClientePersistenceMapper.fromResultSetToModelList(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find clientes by calle and ciudad", e);
        }
    }

    private void executeSave(ClientePersistenceDto dto) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_INSERT)) {
            statement.setString(1, dto.id());
            statement.setString(2, dto.name());
            statement.setString(3, dto.email());
            statement.setString(4, dto.password());
            statement.setObject(5, dto.role(), Types.OTHER);
            statement.setObject(6, dto.status(), Types.OTHER);
            statement.setString(7, dto.calle());
            statement.setString(8, dto.barrio());
            statement.setString(9, dto.ciudad());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw PersistenceException.becauseSaveFailed(dto.id(), e);
        }
    }

    private void executeUpdate(ClientePersistenceDto dto) {
        try (PreparedStatement st = connection.prepareStatement(SQL_UPDATE)) {
            st.setString(1, dto.name());
            st.setString(2, dto.email());
            st.setString(3, dto.password());
            st.setObject(4, dto.role(), Types.OTHER);
            st.setObject(5, dto.status(), Types.OTHER);
            st.setString(6, dto.calle());
            st.setString(7, dto.barrio());
            st.setString(8, dto.ciudad());
            st.setString(9, dto.id());
            st.executeUpdate();
        } catch (SQLException e) {
            throw PersistenceException.becauseUpdateFailed(dto.id(), e);
        }
    }

    private ClienteModel findByIdOrFail(ClienteId id) {
        return getById(id).orElseThrow(() ->
                ClienteNotFoundException.becauseIdWasNotFound(id.value()));
    }
}

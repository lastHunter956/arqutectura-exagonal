package com.rabb.clientsmanagenment.domain.model;

import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteName;
import lombok.Value;

@Value
public class ClienteModel {

    ClienteId id;
    ClienteName name;
    ClienteEmail email;
    String password;
    ClienteRole role;
    ClienteStatus status;

    public static ClienteModel create(
            final ClienteId id,
            final ClienteName name,
            final ClienteEmail email,
            final String password,
            final ClienteRole role) {
        return new ClienteModel(id, name, email, password, role, ClienteStatus.PENDING);
    }

    public static ClienteModel create(
            final ClienteId id,
            final ClienteName name,
            final ClienteEmail email,
            final String password,
            final ClienteRole role,
            final ClienteStatus status) {
        return new ClienteModel(id, name, email, password, role, status);
    }

    public ClienteModel activate() {
        return new ClienteModel(id, name, email, password, role, ClienteStatus.ACTIVE);
    }

    public ClienteModel deactivate() {
        return new ClienteModel(id, name, email, password, role, ClienteStatus.INACTIVE);
    }
}
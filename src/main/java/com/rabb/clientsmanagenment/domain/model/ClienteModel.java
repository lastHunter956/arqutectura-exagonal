package com.rabb.clientsmanagenment.domain.model;

import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.valueobject.*;
import lombok.Value;

@Value
public class ClienteModel {

    ClienteId id;
    ClienteName name;
    ClienteEmail email;
    String password;
    ClienteRole role;
    ClienteStatus status;
    ClienteDireccion direccion;

    private ClienteModel(
            ClienteId id,
            ClienteName name,
            ClienteEmail email,
            String password,
            ClienteRole role,
            ClienteStatus status,
            ClienteDireccion direccion
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
        this.direccion = direccion;
    }

    public static ClienteModel create(
            ClienteId id,
            ClienteName name,
            ClienteEmail email,
            String password,
            ClienteRole role,
            ClienteDireccion direccion
    ) {
        return new ClienteModel(
                id,
                name,
                email,
                password,
                role,
                ClienteStatus.PENDING,
                direccion
        );
    }

    public static ClienteModel create(
            ClienteId id,
            ClienteName name,
            ClienteEmail email,
            String password,
            ClienteRole role,
            ClienteStatus status,
            ClienteDireccion direccion
    ) {
        return new ClienteModel(
                id,
                name,
                email,
                password,
                role,
                status,
                direccion
        );
    }

    public ClienteModel activate() {
        return new ClienteModel(
                id,
                name,
                email,
                password,
                role,
                ClienteStatus.ACTIVE,
                direccion
        );
    }

    public ClienteModel deactivate() {
        return new ClienteModel(
                id,
                name,
                email,
                password,
                role,
                ClienteStatus.INACTIVE,
                direccion
        );
    }
}
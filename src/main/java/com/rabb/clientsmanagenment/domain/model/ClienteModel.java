package com.rabb.clientsmanagenment.domain.model;
import com.rabb.clientsmanagenment.domain.enums.ClienteRole;
import com.rabb.clientsmanagenment.domain.enums.ClienteStatus;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteEmail;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteName;
public class ClienteModel {
    private final ClienteId id;
    private final ClienteName name;
    private final ClienteEmail email;
    private final ClienteRole role;
    private final ClienteStatus status;

    private ClienteModel(final ClienteId id, final ClienteName name, final ClienteEmail email, final ClienteRole role, final ClienteStatus status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public static ClienteModel create(
            final ClienteId id,
            final ClienteName name,
            final ClienteEmail email,
            final ClienteRole role) {
        return new ClienteModel(id, name, email, role, ClienteStatus.PENDING);
    }

    public ClienteModel activate() {
        return new ClienteModel(this.id, this.name, this.email, this.role, ClienteStatus.ACTIVE);
    }

    public ClienteModel deactivate() {
        return new ClienteModel(this.id, this.name, this.email, this.role, ClienteStatus.INACTIVE);
    }

    public ClienteId getId() {
        return id;
    }

    public ClienteName getName() {
        return name;
    }

    public ClienteEmail getEmail() {
        return email;
    }

    public ClienteRole getRole() {
        return role;
    }

    public ClienteStatus getStatus() {
        return status;
    }

    public static ClienteModel create(
            final ClienteId id,
            final ClienteName name,
            final ClienteEmail email,
            final ClienteRole role,
            final ClienteStatus status) { // <-- Ahora acepta los 5 parámetros
        return new ClienteModel(id, name, email, role, status);
    }
}


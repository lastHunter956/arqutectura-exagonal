package com.rabb.clientsmanagenment.domain.event;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.Map;
public final class ClienteCreatedDomainEvent extends DomainEvent {
    private static final String EVENT_NAME = "cliente.created";

    private final ClienteModel cliente;

    public ClienteCreatedDomainEvent(final ClienteModel cliente) {
        super(EVENT_NAME);
        this.cliente = cliente;
    }

    @Override
    public Map<String, String> payload() {
        return Map.of(
                "id", cliente.getId().value(),
                "name", cliente.getName().value(),
                "email", cliente.getEmail().value(),
                "role", cliente.getRole().name(),
                "status", cliente.getStatus().name());
    }
}
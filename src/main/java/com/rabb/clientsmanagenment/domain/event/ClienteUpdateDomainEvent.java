package com.rabb.clientsmanagenment.domain.event;
import com.jcaa.usersmanagement.domain.event.DomainEvent;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.Map;
public class ClienteUpdateDomainEvent extends DomainEvent {
    private static final String EVENT_NAME = "user.updated";

    private final ClienteModel cliente;

    public ClienteUpdateDomainEvent(final ClienteModel cliente) {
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


package com.rabb.clientsmanagenment.domain.event;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import java.util.Map;
public final class ClienteDeletedDomainEvent extends DomainEvent {
    private static final String EVENT_NAME = "cliente.deleted";
    private final ClienteId ClienteId;
    public ClienteDeletedDomainEvent(final ClienteId ClienteId) {
        super(EVENT_NAME);
        this.ClienteId = ClienteId;
    }
    @Override
    public Map<String, String> payload() {
        return Map.of("id", ClienteId.value());
    }
}

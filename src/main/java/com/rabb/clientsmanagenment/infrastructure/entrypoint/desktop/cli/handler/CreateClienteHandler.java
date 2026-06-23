package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;

import com.rabb.clientsmanagenment.domain.exception.ClienteAlreadyExistsException;
import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ClienteResponsePrinter;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.CreateClienteRequest;
import java.util.Arrays;
import java.util.UUID;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class CreateClienteHandler implements OperationHandler {

    private final ClienteController clienteController;
    private final ConsoleIO console;
    private final ClienteResponsePrinter printer;

    @Override
    public void handle() {
        final String id = readValidUuid();
        final String name = console.readRequired("Name                            : ");
        final String email = console.readRequired("Email                           : ");

        final char[] passwordChars = console.readRequired("Password                        : ").toCharArray();
        final String password = new String(passwordChars);

        final String role = console.readRequired("Role (ADMIN / MEMBER / REVIEWER): ");
        final String status = console.readRequired("Status (ACTIVE / INACTIVE...)   : ");
        final String calle = console.readRequired("Calle                           : ");
        final String barrio = console.readRequired("Barrio                          : ");
        final String ciudad = console.readRequired("Ciudad                          : ");

        try {
            final ClienteResponse created =
                    clienteController.createCliente(new CreateClienteRequest(
                            id, name, email, role, status, calle, barrio, password, ciudad
                    ));
            console.println("\n  Cliente created successfully.");
            printer.print(created);
        } catch (final ClienteAlreadyExistsException exception) {
            console.println("  Error: " + exception.getMessage());
        } finally {

            Arrays.fill(passwordChars, '0');
        }
    }

    private String readValidUuid() {
        final String suggested = ClienteId.nextId().value();
        console.println("  Suggested ID: " + suggested);
        console.println("  (Format: UUID, e.g. xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)");

        while (true) {
            final String input = console.readRequired("ID                              : ");
            try {
                UUID.fromString(input);
                return input;
            } catch (final IllegalArgumentException e) {
                console.println("  Invalid UUID format. Please enter a valid UUID.");
                console.println("  Suggested ID: " + suggested);
            }
        }
    }
}
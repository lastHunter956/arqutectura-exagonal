package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;


import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ClienteResponsePrinter;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.UpdateClienteRequest;
import com.sun.mail.iap.Response;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UpdateClienteHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    final String id       = console.readRequired("Cliente ID                                       : ");
    final String name     = console.readRequired("New name                                      : ");
    final String email    = console.readRequired("New email                                     : ");
    final String password = console.readOptional("New password (leave blank to keep current)    : ");
    final String role     = console.readRequired("Role   (ADMIN / MEMBER / REVIEWER)            : ");
    final String status   = console.readRequired("Status (ACTIVE / INACTIVE / PENDING / BLOCKED): ");
      final String calle    = console.readRequired("New calle                                     : ");
      final String barrio   = console.readRequired("New barrio                                    : ");
      final String ciudad   = console.readRequired("New ciudad                                    : ");
    try {
      final ClienteResponse updated = clienteController.updateCliente(
              new UpdateClienteRequest(
                      id,
                      name,
                      email,
                      password.isBlank() ? null : password,
                      role,
                      status,
                      calle,
                      barrio,
                      ciudad
              ));
      console.println("\n  Cliente updated successfully.");
      printer.print(updated);
    } catch (final ClienteNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
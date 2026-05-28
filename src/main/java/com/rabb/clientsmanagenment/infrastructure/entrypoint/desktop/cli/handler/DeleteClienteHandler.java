package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;
import com.rabb.clientsmanagenment.domain.exception.ClienteNotFoundException;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class DeleteClienteHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final String id = console.readRequired("Cliente ID to delete: ");
    try {
      clienteController.deleteCliente(id);
      console.println("  Cliente deleted successfully.");
    } catch (final ClienteNotFoundException exception) {
      console.println("  Not found: " + exception.getMessage());
    }
  }
}
package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;

import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ClienteResponsePrinter;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class FindClienteByNombreHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    final List<String> nombres = clienteController.getAllNombres();

    if (nombres.isEmpty()) {
      console.println("  No names found in the database.");
      return;
    }

    console.println();
    console.println("  ==========================================");
    console.println("    Available Names");
    console.println("  ==========================================");
    for (int i = 0; i < nombres.size(); i++) {
      console.printf("    [%d] %s%n", i + 1, nombres.get(i));
    }
    console.println("  ==========================================");

    final int choice = console.readInt("\n  Select a name number: ");

    if (choice < 1 || choice > nombres.size()) {
      console.println("  Invalid selection. Please try again.");
      return;
    }

    final String selectedNombre = nombres.get(choice - 1);
    console.printf("%n  Clients with name: %s%n", selectedNombre);

    final List<ClienteResponse> clientes = clienteController.getClientesByNombre(selectedNombre);
    printer.printList(clientes);
  }
}

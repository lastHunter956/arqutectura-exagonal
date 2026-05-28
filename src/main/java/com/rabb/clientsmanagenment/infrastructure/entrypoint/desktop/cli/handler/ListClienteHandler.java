package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ClienteResponsePrinter;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public final class ListClienteHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    final List<ClienteResponse> clientes = clienteController.listAllClientes();
    printer.printList(clientes);
  }
}
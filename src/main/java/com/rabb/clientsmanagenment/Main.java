package com.rabb.clientsmanagenment;


import com.rabb.clientsmanagenment.infrastructure.config.DependencyContainer;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.ClienteManagementCli;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(final String[] args) {
        log.info("Starting Clients Management System...");
        final DependencyContainer container = new DependencyContainer();
        try (final Scanner scanner = new Scanner(System.in)) {
            new ClienteManagementCli(container.clienteController(), new ConsoleIO(scanner, System.out)).start();
        }
    }
}
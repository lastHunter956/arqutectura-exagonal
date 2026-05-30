package com.rabb.clientsmanagenment.infrastructure.adapter.persistence.config;

public record DatabaseConfig(
    String host, int port, String databasename, String username, String password) {
  private static final String URL_TEMPLATE =
          "jdbc:postgresql://%s:%d/%s";

  public String buildJdbcUrl() {
    return String.format(URL_TEMPLATE, host, port, databasename);
  }
}

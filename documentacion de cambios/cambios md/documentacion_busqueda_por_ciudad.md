# Documentación de Implementación: Buscar Clientes por Ciudad (Opción 7)

## 1. Descripción General

Se implementó una nueva funcionalidad en el sistema CLI de gestión de clientes que permite **buscar y listar clientes filtrados por ciudad**. La funcionalidad se agregó como la **opción [7]** del menú principal.

### Flujo de usuario
1. El usuario selecciona `[7] Find clients by city` en el menú principal
2. El sistema consulta la base de datos y muestra una lista numerada de todas las ciudades disponibles
3. El usuario selecciona una ciudad ingresando su número
4. El sistema muestra todos los clientes que pertenecen a esa ciudad con su información completa

---

## 2. Arquitectura del Proyecto

El proyecto sigue una **Arquitectura Hexagonal (Ports & Adapters)** combinada con **DDD (Domain-Driven Design)**. Los cambios respetan estrictamente esta estructura:

```mermaid
graph TB
    subgraph "Capa de Infraestructura"
        CLI["CLI / Handler"]
        Controller["Controller"]
        Repository["Repository PostgreSQL"]
        DI["DependencyContainer"]
    end

    subgraph "Capa de Aplicación"
        UseCase["Use Cases (Ports IN)"]
        Service["Services"]
        PortOut["Ports OUT"]
    end

    subgraph "Capa de Dominio"
        Model["ClienteModel"]
        VO["Value Objects (ClienteCiudad)"]
    end

    CLI --> Controller
    Controller --> UseCase
    UseCase --> Service
    Service --> PortOut
    PortOut --> Repository
    Repository --> Model
    DI -->|"cablea todo"| Controller
```

> [!IMPORTANT]
> Todos los cambios se implementaron respetando la **dirección de dependencias**: las capas externas dependen de las internas, nunca al revés. El dominio no fue modificado.

---

## 3. Resumen de Archivos

### Archivos Nuevos (6 archivos)

| # | Archivo | Capa | Propósito |
|---|---------|------|-----------|
| 1 | `GetAllCiudadesPort.java` | Aplicación (Port OUT) | Contrato para obtener ciudades distintas |
| 2 | `GetClientesByCiudadPort.java` | Aplicación (Port OUT) | Contrato para obtener clientes por ciudad |
| 3 | `GetAllCiudadesUseCase.java` | Aplicación (Port IN) | Caso de uso para listar ciudades |
| 4 | `GetClientesByCiudadUseCase.java` | Aplicación (Port IN) | Caso de uso para buscar por ciudad |
| 5 | `GetAllCiudadesService.java` | Aplicación (Service) | Implementación del caso de uso de ciudades |
| 6 | `GetClientesByCiudadService.java` | Aplicación (Service) | Implementación del caso de uso de búsqueda |
| 7 | `FindClienteByCiudadHandler.java` | Infraestructura (CLI) | Maneja la interacción con el usuario |

### Archivos Modificados (6 archivos)

| # | Archivo | Capa | Tipo de cambio |
|---|---------|------|----------------|
| 1 | `ClienteRepositoryPostgreSQL.java` | Infraestructura (Persistence) | Se agregaron 2 queries SQL y 2 métodos |
| 2 | `PersistenceException.java` | Infraestructura (Persistence) | Se agregaron 2 factory methods |
| 3 | `ClienteController.java` | Infraestructura (Controller) | Se agregaron 2 dependencias y 2 métodos |
| 4 | `MenuOption.java` | Infraestructura (CLI) | Se agregó la opción `FIND_BY_CIUDAD(7)` |
| 5 | `ClienteManagementCli.java` | Infraestructura (CLI) | Se registró el nuevo handler |
| 6 | `DependencyContainer.java` | Infraestructura (Config) | Se cablearon los nuevos componentes |

---

## 4. Detalle de Archivos Creados

---

### 4.1 Port OUT: `GetAllCiudadesPort.java`

**Ruta:** [GetAllCiudadesPort.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/out/GetAllCiudadesPort.java)

**¿Qué es?** Un puerto de salida (interfaz) que define el contrato para obtener todas las ciudades distintas desde la base de datos.

**¿Por qué se creó?** En arquitectura hexagonal, la capa de aplicación no puede depender directamente del repositorio. Se necesita una interfaz (puerto) que la capa de infraestructura implemente.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import java.util.List;

public interface GetAllCiudadesPort {
    List<String> getAllCiudades();
}
```

**Impacto:** Define el contrato que `ClienteRepositoryPostgreSQL` debe implementar. La capa de aplicación solo conoce esta interfaz, no la implementación concreta.

---

### 4.2 Port OUT: `GetClientesByCiudadPort.java`

**Ruta:** [GetClientesByCiudadPort.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/out/GetClientesByCiudadPort.java)

**¿Qué es?** Un puerto de salida que define el contrato para obtener clientes filtrados por ciudad.

**¿Por qué se creó?** Separa la lógica de negocio de la implementación de persistencia, permitiendo cambiar de PostgreSQL a otro motor sin afectar la capa de aplicación.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByCiudadPort {
    List<ClienteModel> getByCiudad(String ciudad);
}
```

**Impacto:** El repositorio debe implementar este método. Retorna `ClienteModel` (entidad de dominio), no DTOs de persistencia.

---

### 4.3 Port IN (Use Case): `GetAllCiudadesUseCase.java`

**Ruta:** [GetAllCiudadesUseCase.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/in/GetAllCiudadesUseCase.java)

**¿Qué es?** Un puerto de entrada (caso de uso) que expone la operación de obtener ciudades hacia la capa de infraestructura (controller).

**¿Por qué se creó?** Sigue el patrón existente del proyecto (ej: `GetAllClienteUseCase`). El controller solo conoce la interfaz del use case, no el servicio concreto.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import java.util.List;

public interface GetAllCiudadesUseCase {
    List<String> execute();
}
```

**Impacto:** El `ClienteController` depende de esta interfaz. Permite intercambiar la implementación del servicio sin modificar el controller.

---

### 4.4 Port IN (Use Case): `GetClientesByCiudadUseCase.java`

**Ruta:** [GetClientesByCiudadUseCase.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/in/GetClientesByCiudadUseCase.java)

**¿Qué es?** Caso de uso para buscar clientes por ciudad. Recibe un `String` con el nombre de la ciudad.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByCiudadUseCase {
    List<ClienteModel> execute(String ciudad);
}
```

**Decisión de diseño:** Se usa `String` en lugar de `ClienteCiudad` como parámetro porque la ciudad viene directamente de la lista de ciudades de la BD (ya validada), evitando re-validar un dato que ya existe.

---

### 4.5 Service: `GetAllCiudadesService.java`

**Ruta:** [GetAllCiudadesService.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/service/GetAllCiudadesService.java)

**¿Qué es?** Implementación del caso de uso `GetAllCiudadesUseCase`. Delega al puerto de salida.

**¿Por qué se creó?** Sigue el patrón existente (ej: `GetAllClientesService`). Es el puente entre el port IN y el port OUT.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllCiudadesUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllCiudadesPort;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class GetAllCiudadesService implements GetAllCiudadesUseCase {
    private final GetAllCiudadesPort getAllCiudadesPort;

    @Override
    public List<String> execute() {
        return getAllCiudadesPort.getAllCiudades();
    }
}
```

**Impacto:** Conecta el caso de uso con el repositorio a través del port OUT. Usa `@RequiredArgsConstructor` de Lombok para inyección por constructor (patrón del proyecto).

---

### 4.6 Service: `GetClientesByCiudadService.java`

**Ruta:** [GetClientesByCiudadService.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/service/GetClientesByCiudadService.java)

**¿Qué es?** Implementación del caso de uso `GetClientesByCiudadUseCase`.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByCiudadUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByCiudadPort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class GetClientesByCiudadService implements GetClientesByCiudadUseCase {
    private final GetClientesByCiudadPort getClientesByCiudadPort;

    @Override
    public List<ClienteModel> execute(final String ciudad) {
        return getClientesByCiudadPort.getByCiudad(ciudad);
    }
}
```

---

### 4.7 Handler: `FindClienteByCiudadHandler.java`

**Ruta:** [FindClienteByCiudadHandler.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/handler/FindClienteByCiudadHandler.java)

**¿Qué es?** El handler que maneja toda la interacción del usuario cuando selecciona la opción 7. Es la pieza central de la funcionalidad visible para el usuario.

**¿Por qué se creó?** Cada opción del menú tiene su propio handler (patrón del proyecto). Separa la lógica de presentación de la lógica de negocio.

**Código completo:**
```java
package com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.handler;

import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ClienteResponsePrinter;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.controller.ClienteController;
import com.rabb.clientsmanagenment.infrastructure.entrypoint.desktop.dto.ClienteResponse;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public final class FindClienteByCiudadHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    // Paso 1: Obtener todas las ciudades de la BD
    final List<String> ciudades = clienteController.getAllCiudades();

    if (ciudades.isEmpty()) {
      console.println("  No cities found in the database.");
      return;
    }

    // Paso 2: Mostrar las ciudades como menú numerado
    console.println();
    console.println("  ==========================================");
    console.println("    Available Cities");
    console.println("  ==========================================");
    for (int i = 0; i < ciudades.size(); i++) {
      console.printf("    [%d] %s%n", i + 1, ciudades.get(i));
    }
    console.println("  ==========================================");

    // Paso 3: Leer la selección del usuario
    final int choice = console.readInt("\n  Select a city number: ");

    if (choice < 1 || choice > ciudades.size()) {
      console.println("  Invalid selection. Please try again.");
      return;
    }

    // Paso 4: Obtener y mostrar los clientes de esa ciudad
    final String selectedCiudad = ciudades.get(choice - 1);
    console.printf("%n  Clients in city: %s%n", selectedCiudad);

    final List<ClienteResponse> clientes =
        clienteController.getClientesByCiudad(selectedCiudad);
    printer.printList(clientes);
  }
}
```

**Impacto:** Es el único archivo nuevo en la capa de infraestructura de entrada. Coordina:
- `clienteController.getAllCiudades()` → para obtener la lista de ciudades
- `console.readInt()` → para leer la selección del usuario
- `clienteController.getClientesByCiudad()` → para obtener los clientes filtrados
- `printer.printList()` → para mostrar los resultados (reutiliza el printer existente)

**Validaciones implementadas:**
- Si no hay ciudades en la BD, muestra mensaje y retorna
- Si el usuario selecciona un número fuera de rango, muestra error y retorna

---

## 5. Detalle de Archivos Modificados

---

### 5.1 `ClienteRepositoryPostgreSQL.java` (Persistencia)

**Ruta:** [ClienteRepositoryPostgreSQL.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/adapter/persistence/repository/ClienteRepositoryPostgreSQL.java)

**¿Qué se modificó?**

#### Cambio 1: Se agregaron 2 nuevas interfaces implementadas

```diff
 public final class ClienteRepositoryPostgreSQL implements
         SaveClientePort,
         UpdateClientePort,
         GetClienteByIdPort,
         GetClienteByEmailPort,
         GetAllClientePort,
-        DeleteClientePort {
+        DeleteClientePort,
+        GetAllCiudadesPort,
+        GetClientesByCiudadPort {
```

**¿Por qué?** El repositorio es la implementación concreta de los puertos de salida. Al implementar estas interfaces, cumple los contratos definidos en la capa de aplicación.

#### Cambio 2: Se agregaron 2 constantes SQL

```diff
+    private static final String SQL_SELECT_DISTINCT_CIUDADES =
+            "SELECT DISTINCT ciudad FROM clientes WHERE ciudad IS NOT NULL ORDER BY ciudad ASC";
+
+    private static final String SQL_SELECT_BY_CIUDAD =
+            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
+                    "FROM clientes WHERE LOWER(ciudad) = LOWER(?) ORDER BY name ASC";
```

**Detalles de los queries:**

| Query | Propósito | Detalles técnicos |
|-------|-----------|-------------------|
| `SQL_SELECT_DISTINCT_CIUDADES` | Obtiene ciudades únicas | Usa `DISTINCT` para no repetir, filtra `NULL`, ordena alfabéticamente |
| `SQL_SELECT_BY_CIUDAD` | Filtra clientes por ciudad | Usa `LOWER()` en ambos lados para búsqueda **case-insensitive**, ordena por nombre |

> [!TIP]
> Se usó `LOWER(ciudad) = LOWER(?)` para que la búsqueda no sea sensible a mayúsculas/minúsculas. Si un cliente tiene "Bogota" y otro "bogota", ambos se encontrarán al buscar por cualquiera de las dos.

#### Cambio 3: Se agregaron 2 métodos

```java
@Override
public List<String> getAllCiudades() {
    try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_CIUDADES)) {
        ResultSet rs = statement.executeQuery();
        List<String> ciudades = new ArrayList<>();
        while (rs.next()) {
            ciudades.add(rs.getString("ciudad"));
        }
        return ciudades;
    } catch (SQLException e) {
        throw PersistenceException.becauseFindAllCiudadesFailed(e);
    }
}

@Override
public List<ClienteModel> getByCiudad(String ciudad) {
    try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_CIUDAD)) {
        statement.setString(1, ciudad);
        ResultSet rs = statement.executeQuery();
        return ClientePersistenceMapper.fromResultSetToModelList(rs);
    } catch (SQLException e) {
        throw PersistenceException.becauseFindByCiudadFailed(ciudad, e);
    }
}
```

**Impacto:** 
- `getAllCiudades()` retorna `List<String>` (no value objects) porque son valores simples para mostrar en el menú
- `getByCiudad()` reutiliza `ClientePersistenceMapper.fromResultSetToModelList()` existente para mapear el `ResultSet` a modelos de dominio
- Ambos manejan `SQLException` con la misma estrategia del proyecto: lo envuelven en `PersistenceException`

#### Cambio 4: Se agregó import

```diff
+import java.util.ArrayList;
```

Necesario para construir manualmente la lista de ciudades en `getAllCiudades()`.

---

### 5.2 `PersistenceException.java`

**Ruta:** [PersistenceException.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/adapter/persistence/exception/PersistenceException.java)

**¿Qué se modificó?** Se agregaron 2 constantes de mensaje y 2 factory methods.

```diff
+  private static final String MESSAGE_ALL_CIUDADES = "Failed to retrieve all ciudades.";
+  private static final String MESSAGE_BY_CIUDAD = "Failed to retrieve clientes for ciudad: '%s'.";
```

```diff
+  public static PersistenceException becauseFindAllCiudadesFailed(final Throwable cause) {
+    return new PersistenceException(MESSAGE_ALL_CIUDADES, cause);
+  }
+
+  public static PersistenceException becauseFindByCiudadFailed(
+      final String ciudad, final Throwable cause) {
+    return new PersistenceException(String.format(MESSAGE_BY_CIUDAD, ciudad), cause);
+  }
```

**¿Por qué?** El proyecto usa el patrón **Factory Method** para crear excepciones con mensajes descriptivos. Cada operación de persistencia tiene su propio factory method con un mensaje específico que incluye contexto (como el nombre de la ciudad).

**Impacto:** Permite que los errores de BD en las nuevas consultas tengan mensajes claros y consistentes con el resto del proyecto.

---

### 5.3 `ClienteController.java`

**Ruta:** [ClienteController.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/controller/ClienteController.java)

**¿Qué se modificó?**

#### Cambio 1: Se agregaron 2 nuevas dependencias

```diff
   private final GetAllClienteUseCase getAllClientesUseCase;
   private final LoginUseCase loginUseCase;
+  private final GetAllCiudadesUseCase getAllCiudadesUseCase;
+  private final GetClientesByCiudadUseCase getClientesByCiudadUseCase;
```

> [!WARNING]
> Al agregar campos al constructor (generado por `@RequiredArgsConstructor` de Lombok), **el orden de los parámetros cambió**. Esto requirió actualizar `DependencyContainer.java` para pasar los nuevos argumentos en el orden correcto.

#### Cambio 2: Se agregaron 2 métodos públicos

```java
public List<String> getAllCiudades() {
    return getAllCiudadesUseCase.execute();
}

public List<ClienteResponse> getClientesByCiudad(final String ciudad) {
    final var clientes = getClientesByCiudadUseCase.execute(ciudad);
    return ClienteDesktopMapper.toResponseList(clientes);
}
```

**Impacto:** 
- `getAllCiudades()` retorna `List<String>` directamente (no necesita mapeo a DTO)
- `getClientesByCiudad()` usa `ClienteDesktopMapper.toResponseList()` existente para convertir `ClienteModel` → `ClienteResponse`
- **Se reutiliza código existente** en lugar de crear nuevos mappers

---

### 5.4 `MenuOption.java`

**Ruta:** [MenuOption.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/menu/MenuOption.java)

**¿Qué se modificó?** Se agregó una nueva constante al enum.

```diff
   LOGIN(6, "Login"),
+  FIND_BY_CIUDAD(7, "Find clients by city"),
   EXIT(0, "Exit");
```

**¿Por qué?** El enum `MenuOption` controla todas las opciones del menú. Cada opción tiene un número y una descripción. El menú se renderiza automáticamente iterando sobre `MenuOption.values()`.

**Impacto:** 
- El menú ahora muestra `[7] Find clients by city` automáticamente
- `MenuOption.fromNumber(7)` ahora retorna `Optional.of(FIND_BY_CIUDAD)`
- `EXIT` se mantiene como `0` al final

**Menú resultante:**
```
  ==========================================
    Main Menu
  ==========================================
    [1] List all clients
    [2] Find client by ID
    [3] Create client
    [4] Update client
    [5] Delete client
    [6] Login
    [7] Find clients by city
    [0] Exit
  ==========================================
```

---

### 5.5 `ClienteManagementCli.java`

**Ruta:** [ClienteManagementCli.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/ClienteManagementCli.java)

**¿Qué se modificó?** Se registró el nuevo handler en el mapa de handlers.

```diff
   private Map<MenuOption, OperationHandler> buildHandlers(final ClienteResponsePrinter printer) {
-    return Map.of(
-        MenuOption.LIST_CLIENTE,  new ListClienteHandler(clienteController, printer),
-        MenuOption.FIND_CLIENTE,  new FindClienteByIdHandler(clienteController, console, printer),
-        ...
-        MenuOption.LOGIN,       new LoginHandler(clienteController, console, printer));
+    final Map<MenuOption, OperationHandler> handlers = new java.util.HashMap<>();
+    handlers.put(MenuOption.LIST_CLIENTE,    new ListClienteHandler(clienteController, printer));
+    handlers.put(MenuOption.FIND_CLIENTE,    new FindClienteByIdHandler(clienteController, console, printer));
+    ...
+    handlers.put(MenuOption.FIND_BY_CIUDAD,  new FindClienteByCiudadHandler(clienteController, console, printer));
+    return handlers;
   }
```

> [!NOTE]
> Se cambió de `Map.of()` a `new HashMap<>()` porque `Map.of()` en Java tiene un **límite de 10 entradas**. Con 7 handlers nos acercamos al límite, y `HashMap` no tiene esta restricción.

**Impacto:** Cuando el usuario selecciona la opción 7, el `runLoop` encuentra el handler correspondiente y ejecuta `FindClienteByCiudadHandler.handle()`.

---

### 5.6 `DependencyContainer.java`

**Ruta:** [DependencyContainer.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/config/DependencyContainer.java)

**¿Qué se modificó?** Se cablearon los nuevos use cases y se pasaron al constructor del controller.

#### Cambio 1: Se instanciaron los nuevos servicios

```diff
         final LoginUseCase loginUseCase =
                 new LoginService(clienteRepository, validator);
+
+        final GetAllCiudadesUseCase getAllCiudadesUseCase =
+                new GetAllCiudadesService(clienteRepository);
+
+        final GetClientesByCiudadUseCase getClientesByCiudadUseCase =
+                new GetClientesByCiudadService(clienteRepository);
```

**Detalle:** Ambos servicios reciben `clienteRepository` como dependencia porque es el mismo repositorio el que implementa los nuevos ports (`GetAllCiudadesPort` y `GetClientesByCiudadPort`).

#### Cambio 2: Se actualizó el constructor del controller

```diff
         this.clienteController =
                 new ClienteController(
                         createClienteUseCase,
                         updateClienteUseCase,
                         deleteClienteUseCase,
                         getClienteByIdUseCase,
                         getAllClientesUseCase,
-                        loginUseCase);
+                        loginUseCase,
+                        getAllCiudadesUseCase,
+                        getClientesByCiudadUseCase);
```

**Impacto:** Este es el archivo que "conecta" todo. Sin estos cambios, los nuevos servicios no estarían disponibles para el controller.

---

## 6. Diagrama de Flujo Completo

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CLI as ClienteManagementCli
    participant H as FindClienteByCiudadHandler
    participant C as ClienteController
    participant S1 as GetAllCiudadesService
    participant S2 as GetClientesByCiudadService
    participant R as ClienteRepositoryPostgreSQL
    participant DB as PostgreSQL

    U->>CLI: Selecciona opción [7]
    CLI->>H: handle()
    
    Note over H,DB: Paso 1: Obtener ciudades
    H->>C: getAllCiudades()
    C->>S1: execute()
    S1->>R: getAllCiudades()
    R->>DB: SELECT DISTINCT ciudad FROM clientes
    DB-->>R: ResultSet con ciudades
    R-->>S1: List de String
    S1-->>C: List de String
    C-->>H: List de String
    
    H->>U: Muestra lista numerada de ciudades
    U->>H: Selecciona número de ciudad
    
    Note over H,DB: Paso 2: Obtener clientes de esa ciudad
    H->>C: getClientesByCiudad("Bogotá")
    C->>S2: execute("Bogotá")
    S2->>R: getByCiudad("Bogotá")
    R->>DB: SELECT ... WHERE LOWER(ciudad) = LOWER('Bogotá')
    DB-->>R: ResultSet con clientes
    R-->>S2: List de ClienteModel
    S2-->>C: List de ClienteModel
    C-->>H: List de ClienteResponse
    
    H->>U: Muestra información completa de cada cliente
```

---

## 7. Patrón de Capas Seguido

Cada capa tiene una responsabilidad específica y los cambios se distribuyeron así:

```mermaid
graph LR
    subgraph "Dominio (SIN CAMBIOS)"
        D["ClienteModel<br/>ClienteCiudad"]
    end

    subgraph "Aplicación"
        PI["Ports IN<br/>• GetAllCiudadesUseCase ✨<br/>• GetClientesByCiudadUseCase ✨"]
        PO["Ports OUT<br/>• GetAllCiudadesPort ✨<br/>• GetClientesByCiudadPort ✨"]
        SV["Services<br/>• GetAllCiudadesService ✨<br/>• GetClientesByCiudadService ✨"]
    end

    subgraph "Infraestructura"
        CT["Controller 📝"]
        RP["Repository 📝"]
        HD["Handler ✨"]
        MN["MenuOption 📝"]
        CL["CLI 📝"]
        DC["DependencyContainer 📝"]
        PE["PersistenceException 📝"]
    end

    PI --> SV
    SV --> PO
    CT --> PI
    PO --> RP
    HD --> CT
    CL --> HD
    DC --> CT
    DC --> SV
    RP --> D
```

> ✨ = Archivo nuevo | 📝 = Archivo modificado

---

## 8. Cómo Compilar y Probar

```bash
# Reconstruir la imagen Docker con los nuevos cambios
make build

# Ejecutar el entorno de clientes
make run-clients
```

Al ejecutar, el menú mostrará la nueva opción `[7] Find clients by city`. Al seleccionarla, se listarán las ciudades disponibles y podrás elegir una para ver sus clientes.

---

## 9. Ejemplo de Ejecución Esperada

```
  ==========================================
    Main Menu
  ==========================================
    [1] List all clients
    [2] Find client by ID
    [3] Create client
    [4] Update client
    [5] Delete client
    [6] Login
    [7] Find clients by city
    [0] Exit
  ==========================================

  Option: 7

  ==========================================
    Available Cities
  ==========================================
    [1] Bogotá
    [2] Medellín
    [3] Cali
  ==========================================

  Select a city number: 2

  Clients in city: Medellín

  Total: 2 cliente(s)
----------------------------------------------------
  ID         : abc-123
  Name       : Juan Pérez
  Email      : juan@email.com
  Role       : USER
  Status     : ACTIVE
  Calle      : Calle 50
  Barrio     : El Poblado
  Ciudad     : Medellín
----------------------------------------------------
  ID         : def-456
  Name       : María García
  Email      : maria@email.com
  Role       : ADMIN
  Status     : ACTIVE
  Calle      : Carrera 70
  Barrio     : Laureles
  Ciudad     : Medellín
----------------------------------------------------
```

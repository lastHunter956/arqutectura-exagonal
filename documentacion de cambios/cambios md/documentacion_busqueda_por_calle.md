# Documentación de Implementación: Buscar Clientes por Calle (Opción 9)

## 1. Descripción General

Se implementó una nueva funcionalidad en el sistema CLI de gestión de clientes que permite **buscar y listar clientes filtrados por una calle específica de una ciudad**. La funcionalidad se agregó como la **opción [9]** del menú principal.

### Flujo de usuario
1. El usuario selecciona `[9] Find clients by street` en el menú principal.
2. El sistema consulta la base de datos y muestra una lista numerada de todas las ciudades disponibles.
3. El usuario selecciona una ciudad ingresando su número.
4. El sistema consulta la base de datos y muestra una lista numerada de todas las calles de los clientes registrados que pertenecen a la ciudad seleccionada, sin repetirse y en orden alfabético.
5. El usuario selecciona una calle ingresando su número.
6. El sistema muestra todos los clientes que tienen ese nombre de calle y ciudad con su información completa.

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
> Todos los cambios se implementaron respetando la **dirección de dependencias**: las capas externas dependen de las internas. La base de datos y el esquema no fueron modificados.

---

## 3. Resumen de Archivos

### Archivos Nuevos (7 archivos)

| # | Archivo | Capa | Propósito |
|---|---------|------|-----------|
| 1 | `GetAllCallesByCiudadPort.java` | Aplicación (Port OUT) | Contrato para obtener calles distintas por ciudad |
| 2 | `GetClientesByCalleAndCiudadPort.java` | Aplicación (Port OUT) | Contrato para obtener clientes filtrando por calle y ciudad |
| 3 | `GetAllCallesByCiudadUseCase.java` | Aplicación (Port IN) | Caso de uso para listar las calles |
| 4 | `GetClientesByCalleAndCiudadUseCase.java` | Aplicación (Port IN) | Caso de uso para buscar por calle y ciudad |
| 5 | `GetAllCallesByCiudadService.java` | Aplicación (Service) | Implementación del caso de uso de calles |
| 6 | `GetClientesByCalleAndCiudadService.java` | Aplicación (Service) | Implementación del caso de uso de búsqueda de clientes |
| 7 | `FindClienteByCalleHandler.java` | Infraestructura (CLI) | Maneja la interacción en cascada (Ciudad -> Calle) con el usuario |

### Archivos Modificados (5 archivos)

| # | Archivo | Capa | Tipo de cambio |
|---|---------|------|----------------|
| 1 | `ClienteRepositoryPostgreSQL.java` | Infraestructura (Persistence) | Se agregaron 2 queries SQL y la implementación de los 2 nuevos Ports |
| 2 | `ClienteController.java` | Infraestructura (Controller) | Se agregaron 2 dependencias y 2 métodos expuestos a la CLI |
| 3 | `MenuOption.java` | Infraestructura (CLI) | Se agregó la opción `FIND_BY_CALLE(9)` |
| 4 | `ClienteManagementCli.java` | Infraestructura (CLI) | Se registró el nuevo handler en el mapa de opciones |
| 5 | `DependencyContainer.java` | Infraestructura (Config) | Se instanciaron los nuevos servicios y se inyectaron al controller |

---

## 4. Detalle de Archivos Creados

### 4.1 Port OUT: `GetAllCallesByCiudadPort.java` & `GetClientesByCalleAndCiudadPort.java`

Son las interfaces que definen el contrato hacia la capa de persistencia.

**Código de `GetAllCallesByCiudadPort.java`:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import java.util.List;

public interface GetAllCallesByCiudadPort {
    List<String> getAllCallesByCiudad(String ciudad);
}
```

**Código de `GetClientesByCalleAndCiudadPort.java`:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByCalleAndCiudadPort {
    List<ClienteModel> getByCalleAndCiudad(String calle, String ciudad);
}
```

### 4.2 Port IN (Use Case): `GetAllCallesByCiudadUseCase.java` & `GetClientesByCalleAndCiudadUseCase.java`

Las interfaces que exponen las funcionalidades para la capa de presentación (Controller). Mismos métodos y firmas que los Ports de salida.

**Código de `GetAllCallesByCiudadUseCase.java`:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import java.util.List;

public interface GetAllCallesByCiudadUseCase {
    List<String> execute(String ciudad);
}
```

**Código de `GetClientesByCalleAndCiudadUseCase.java`:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByCalleAndCiudadUseCase {
    List<ClienteModel> execute(String calle, String ciudad);
}
```

### 4.3 Service: `GetAllCallesByCiudadService.java` & `GetClientesByCalleAndCiudadService.java`

Implementan los Casos de Uso (Ports IN) y delegan la ejecución hacia la persistencia (Ports OUT). Se utilizó Lombok `@RequiredArgsConstructor` para la inyección de dependencias.

**Código de `GetAllCallesByCiudadService.java`:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllCallesByCiudadUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllCallesByCiudadPort;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public final class GetAllCallesByCiudadService implements GetAllCallesByCiudadUseCase {
    private final GetAllCallesByCiudadPort getAllCallesByCiudadPort;

    @Override
    public List<String> execute(final String ciudad) {
        return getAllCallesByCiudadPort.getAllCallesByCiudad(ciudad);
    }
}
```

**Código de `GetClientesByCalleAndCiudadService.java`:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByCalleAndCiudadUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByCalleAndCiudadPort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public final class GetClientesByCalleAndCiudadService implements GetClientesByCalleAndCiudadUseCase {
    private final GetClientesByCalleAndCiudadPort getClientesByCalleAndCiudadPort;

    @Override
    public List<ClienteModel> execute(final String calle, final String ciudad) {
        return getClientesByCalleAndCiudadPort.getByCalleAndCiudad(calle, ciudad);
    }
}
```

### 4.4 Handler: `FindClienteByCalleHandler.java`

El orquestador visual para el usuario.
- Obtiene y muestra todas las ciudades, lee la selección.
- Obtiene y muestra las calles únicas de la ciudad seleccionada.
- Lee la selección de la calle.
- Imprime la lista de clientes final.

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
public final class FindClienteByCalleHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    final List<String> ciudades = clienteController.getAllCiudades();

    if (ciudades.isEmpty()) {
      console.println("  No cities found in the database.");
      return;
    }

    console.println();
    console.println("  ==========================================");
    console.println("    Available Cities");
    console.println("  ==========================================");
    for (int i = 0; i < ciudades.size(); i++) {
      console.printf("    [%d] %s%n", i + 1, ciudades.get(i));
    }
    console.println("  ==========================================");

    final int choiceCiudad = console.readInt("\n  Select a city number: ");

    if (choiceCiudad < 1 || choiceCiudad > ciudades.size()) {
      console.println("  Invalid selection. Please try again.");
      return;
    }

    final String selectedCiudad = ciudades.get(choiceCiudad - 1);
    
    final List<String> calles = clienteController.getAllCallesByCiudad(selectedCiudad);

    if (calles.isEmpty()) {
      console.println("  No streets found in the selected city.");
      return;
    }

    console.println();
    console.println("  ==========================================");
    console.println("    Available Streets in " + selectedCiudad);
    console.println("  ==========================================");
    for (int i = 0; i < calles.size(); i++) {
      console.printf("    [%d] %s%n", i + 1, calles.get(i));
    }
    console.println("  ==========================================");

    final int choiceCalle = console.readInt("\n  Select a street number: ");

    if (choiceCalle < 1 || choiceCalle > calles.size()) {
      console.println("  Invalid selection. Please try again.");
      return;
    }

    final String selectedCalle = calles.get(choiceCalle - 1);
    console.printf("%n  Clients in street: %s, %s%n", selectedCalle, selectedCiudad);

    final List<ClienteResponse> clientes = clienteController.getClientesByCalleAndCiudad(selectedCalle, selectedCiudad);
    printer.printList(clientes);
  }
}
```

---

## 5. Detalle de Archivos Modificados

### 5.1 `ClienteRepositoryPostgreSQL.java` (Persistencia)
- **Implementación de Interfaces:** Se añadió `implements GetAllCallesByCiudadPort, GetClientesByCalleAndCiudadPort`.

```diff
  public final class ClienteRepositoryPostgreSQL implements
...
          GetAllCiudadesPort,
          GetClientesByCiudadPort,
          GetAllNombresPort,
-         GetClientesByNombrePort {
+         GetClientesByNombrePort,
+         GetAllCallesByCiudadPort,
+         GetClientesByCalleAndCiudadPort {
```

- **Queries SQL Añadidas:**
  ```java
  private static final String SQL_SELECT_DISTINCT_CALLES_BY_CIUDAD =
          "SELECT DISTINCT calle FROM clientes WHERE calle IS NOT NULL AND LOWER(ciudad) = LOWER(?) ORDER BY calle ASC";

  private static final String SQL_SELECT_BY_CALLE_AND_CIUDAD =
          "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
                  "FROM clientes WHERE LOWER(calle) = LOWER(?) AND LOWER(ciudad) = LOWER(?) ORDER BY name ASC";
  ```

- **Métodos Implementados:**
  ```java
    @Override
    public List<String> getAllCallesByCiudad(String ciudad) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_CALLES_BY_CIUDAD)) {
            statement.setString(1, ciudad);
            ResultSet rs = statement.executeQuery();
            List<String> calles = new ArrayList<>();
            while (rs.next()) {
                calles.add(rs.getString("calle"));
            }
            return calles;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find calles by ciudad: " + ciudad, e);
        }
    }

    @Override
    public List<ClienteModel> getByCalleAndCiudad(String calle, String ciudad) {
        try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_CALLE_AND_CIUDAD)) {
            statement.setString(1, calle);
            statement.setString(2, ciudad);
            ResultSet rs = statement.executeQuery();
            return ClientePersistenceMapper.fromResultSetToModelList(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find clientes by calle and ciudad", e);
        }
    }
  ```

### 5.2 `ClienteController.java`
Se inyectaron los dos nuevos Casos de Uso y se expusieron dos nuevos métodos públicos (`getAllCallesByCiudad` y `getClientesByCalleAndCiudad`) que mapean las respuestas de dominio a `ClienteResponse` utilizando `ClienteDesktopMapper`.

```diff
+  private final GetAllCallesByCiudadUseCase getAllCallesByCiudadUseCase;
+  private final GetClientesByCalleAndCiudadUseCase getClientesByCalleAndCiudadUseCase;
```

```java
  public List<String> getAllCallesByCiudad(final String ciudad) {
    return getAllCallesByCiudadUseCase.execute(ciudad);
  }

  public List<ClienteResponse> getClientesByCalleAndCiudad(final String calle, final String ciudad) {
    final var clientes = getClientesByCalleAndCiudadUseCase.execute(calle, ciudad);
    return ClienteDesktopMapper.toResponseList(clientes);
  }
```

### 5.3 `MenuOption.java` & `ClienteManagementCli.java`
- Se insertó la enumeración `FIND_BY_CALLE(9, "Find clients by street")` en `MenuOption`.

```diff
   LOGIN(6, "Login"),
   FIND_BY_CIUDAD(7, "Find clients by city"),
   FIND_BY_NOMBRE(8, "Find clients by name"),
+  FIND_BY_CALLE(9, "Find clients by street"),
   EXIT(0, "Exit");
```

- Se registró la correspondencia entre la opción y el `FindClienteByCalleHandler` dentro de `ClienteManagementCli`.

```diff
     handlers.put(MenuOption.FIND_BY_CIUDAD,  new FindClienteByCiudadHandler(clienteController, console, printer));
     handlers.put(MenuOption.FIND_BY_NOMBRE,  new FindClienteByNombreHandler(clienteController, console, printer));
+    handlers.put(MenuOption.FIND_BY_CALLE,   new FindClienteByCalleHandler(clienteController, console, printer));
     return handlers;
```

### 5.4 `DependencyContainer.java`
Se construyeron e inyectaron el `GetAllCallesByCiudadService` y `GetClientesByCalleAndCiudadService` hacia el `ClienteController` usando el `clienteRepository`.

```diff
+        final GetAllCallesByCiudadUseCase getAllCallesByCiudadUseCase =
+                new GetAllCallesByCiudadService(clienteRepository);
+
+        final GetClientesByCalleAndCiudadUseCase getClientesByCalleAndCiudadUseCase =
+                new GetClientesByCalleAndCiudadService(clienteRepository);

         this.clienteController =
                 new ClienteController(
                         createClienteUseCase,
...
                         getAllCiudadesUseCase,
                         getClientesByCiudadUseCase,
                         getAllNombresUseCase,
-                        getClientesByNombreUseCase);
+                        getClientesByNombreUseCase,
+                        getAllCallesByCiudadUseCase,
+                        getClientesByCalleAndCiudadUseCase);
```

---

## 6. Diagrama de Flujo Completo

```mermaid
sequenceDiagram
    participant U as Usuario
    participant CLI as CLI (Handler)
    participant C as Controller
    participant S as Services
    participant R as Repository
    participant DB as Base de Datos

    U->>CLI: Selecciona opción [9]
    CLI->>C: getAllCiudades()
    C->>S: execute()
    S->>R: getAllCiudades()
    R->>DB: Query de ciudades
    DB-->>CLI: Lista de ciudades
    
    CLI->>U: Muestra menú de ciudades
    U->>CLI: Elige ciudad (ej. "Bogotá")
    
    CLI->>C: getAllCallesByCiudad("Bogotá")
    C->>S: execute("Bogotá")
    S->>R: getAllCallesByCiudad("Bogotá")
    R->>DB: SELECT DISTINCT calle WHERE ciudad='Bogotá'
    DB-->>CLI: Lista de calles
    
    CLI->>U: Muestra menú de calles
    U->>CLI: Elige calle (ej. "Calle 100")
    
    CLI->>C: getClientesByCalleAndCiudad("Calle 100", "Bogotá")
    C->>S: execute("Calle 100", "Bogotá")
    S->>R: getByCalleAndCiudad("Calle 100", "Bogotá")
    R->>DB: SELECT * WHERE calle='Calle 100' AND ciudad='Bogotá'
    DB-->>CLI: Lista de clientes (Dominio -> DTO)
    
    CLI->>U: Muestra clientes encontrados
```

---

## 7. Patrón de Capas Seguido

```mermaid
graph LR
    subgraph "Aplicación"
        PI["Ports IN (Use Cases)"]
        PO["Ports OUT"]
        SV["Services"]
    end

    subgraph "Infraestructura"
        CT["Controller"]
        RP["Repository PostgreSQL"]
        HD["FindClienteByCalleHandler"]
        MN["MenuOption"]
        CL["ClienteManagementCli"]
        DC["DependencyContainer"]
    end

    PI --> SV
    SV --> PO
    CT --> PI
    PO --> RP
    HD --> CT
    CL --> HD
    DC --> CT
    DC --> SV
```

---

## 8. Cómo Compilar y Probar

```bash
# Detener contenedores activos
make down

# Reconstruir la imagen Docker
make build

# Iniciar el entorno de clientes
make run-clients
```

---

## 9. Ejemplo de Ejecución Esperada

```
  ==========================================
    Main Menu
  ==========================================
...
    [7] Find clients by city
    [8] Find clients by name
    [9] Find clients by street
    [0] Exit
  ==========================================

  Option: 9

  ==========================================
    Available Cities
  ==========================================
    [1] Bogotá
    [2] Medellín

  Select a city number: 1

  ==========================================
    Available Streets in Bogotá
  ==========================================
    [1] Calle 100
    [2] Carrera 7

  Select a street number: 1

  Clients in street: Calle 100, Bogotá
----------------------------------------------------
  ID         : a1b2c3d4
  Name       : Pedro Pablo
...
```

---

## 10. Guía para Replicar la Funcionalidad (Ej: Búsqueda por Barrio)

Para agregar un comportamiento en cascada idéntico para buscar por otro criterio (por ejemplo, buscar primero por Ciudad y luego por **Barrio**), debes crear y alterar los siguientes componentes respetando las capas:

### Paso 1: Crear los Puertos (Application Layer)
- Crea `GetAllBarriosByCiudadPort.java` en `application/port/out` que retorne `List<String> getAllBarriosByCiudad(String ciudad);`
- Crea `GetClientesByBarrioAndCiudadPort.java` en `application/port/out` que retorne `List<ClienteModel> getByBarrioAndCiudad(String barrio, String ciudad);`
- Realiza lo equivalente para los Casos de Uso de entrada en `application/port/in` (`GetAllBarriosByCiudadUseCase` y `GetClientesByBarrioAndCiudadUseCase`).

### Paso 2: Crear los Servicios (Application Layer)
- En `application/service`, crea `GetAllBarriosByCiudadService.java` que implemente `GetAllBarriosByCiudadUseCase` e inyecte y llame a `GetAllBarriosByCiudadPort`.
- Crea `GetClientesByBarrioAndCiudadService.java` que implemente `GetClientesByBarrioAndCiudadUseCase` llamando al puerto correspondiente.

### Paso 3: Implementar en la Base de Datos (Infrastructure Layer)
- En `ClienteRepositoryPostgreSQL.java`, implementa las dos nuevas interfaces `GetAllBarriosByCiudadPort, GetClientesByBarrioAndCiudadPort`.
- Agrega las consultas SQL necesarias:
  ```java
  // Traer barrios únicos de una ciudad
  private static final String SQL_SELECT_DISTINCT_BARRIOS_BY_CIUDAD = 
    "SELECT DISTINCT barrio FROM clientes WHERE barrio IS NOT NULL AND LOWER(ciudad) = LOWER(?) ORDER BY barrio ASC";

  // Traer clientes según el barrio y la ciudad
  private static final String SQL_SELECT_BY_BARRIO_AND_CIUDAD = 
    "SELECT id, name, ... FROM clientes WHERE LOWER(barrio) = LOWER(?) AND LOWER(ciudad) = LOWER(?) ORDER BY name ASC";
  ```
- Desarrolla los métodos que preparan los enunciados (`PreparedStatement`), asignan los parámetros, ejecutan la consulta y devuelven `List<String>` o `List<ClienteModel>`.

### Paso 4: Actualizar el Controller (Infrastructure Layer)
- En `ClienteController.java`, inyecta los dos nuevos Casos de Uso (`GetAllBarriosByCiudadUseCase`, etc.).
- Crea dos métodos públicos (`getAllBarriosByCiudad` y `getClientesByBarrioAndCiudad`) que consuman esos casos de uso y utilicen el `ClienteDesktopMapper` (para las respuestas de tipo `ClienteResponse`).

### Paso 5: Modificar la Interfaz CLI y Handlers (Infrastructure Layer)
- Modifica `MenuOption.java` agregando `FIND_BY_BARRIO(10, "Find clients by neighborhood")`.
- Clona un handler como el de calle y llámalo `FindClienteByBarrioHandler.java`. Cambia todas las menciones de "calle" por "barrio", llama a `getAllBarriosByCiudad` y luego a `getClientesByBarrioAndCiudad` usando las elecciones del usuario.
- Registra el nuevo manejador en `ClienteManagementCli.java` (añádelo al mapa de `handlers`).

### Paso 6: Inyección de Dependencias (Infrastructure Layer)
- Entra a `DependencyContainer.java`, crea las instancias de `GetAllBarriosByCiudadService` y `GetClientesByBarrioAndCiudadService` (inyectándoles el `clienteRepository`).
- Actualiza el constructor del `ClienteController` para pasar los nuevos servicios creados en el orden esperado.

Finalmente, reconstruye el proyecto con `make build`.

# Documentación de Implementación: Buscar Clientes por Nombre (Opción 8) y Validación de ID en Creación

## 1. Descripción General

Se implementaron **dos nuevas funcionalidades** en el sistema CLI de gestión de clientes:

### Funcionalidad 1: Búsqueda de Clientes por Nombre (Opción 8)

Se agregó la **opción [8]** al menú principal que permite **buscar y listar clientes filtrados por nombre**. El flujo es idéntico al de búsqueda por ciudad (opción 7), pero filtrando por el nombre del cliente.

#### Flujo de usuario
1. El usuario selecciona `[8] Find clients by name` en el menú principal
2. El sistema consulta la base de datos y muestra una lista numerada de todos los nombres únicos registrados, **sin repetirse y en orden alfabético**
3. El usuario selecciona un nombre ingresando su número
4. El sistema muestra todos los clientes que tienen ese nombre con su información completa

### Funcionalidad 2: Validación de ID en Creación de Cliente

Se mejoró la **opción [3] Create client** para validar el formato del ID (UUID) **en tiempo real** antes de continuar con los demás campos. El sistema:

1. Genera y muestra un UUID sugerido automáticamente
2. Muestra el formato esperado (`xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx`)
3. **No permite avanzar** hasta que el usuario ingrese un UUID válido
4. Si el formato es inválido, muestra error y repite la sugerencia

> [!IMPORTANT]
> No se modificó la base de datos en ninguno de los cambios. Todas las modificaciones son exclusivamente en el código Java.

---

## 2. Estructura del Proyecto y Arquitectura Hexagonal

El proyecto sigue una **Arquitectura Hexagonal (Ports & Adapters)** combinada con **DDD (Domain-Driven Design)**. A continuación se explica cada concepto y capa en detalle.

### 2.1 ¿Qué es la Arquitectura Hexagonal?

La arquitectura hexagonal (también llamada **Ports & Adapters**) es un patrón de diseño que separa la lógica de negocio de los detalles de infraestructura. La idea central es que el **dominio** (el corazón del sistema) no depende de nada externo: ni de bases de datos, ni de interfaces de usuario, ni de frameworks.

```mermaid
graph TB
    subgraph "🔵 Capa de Infraestructura (Exterior)"
        CLI["🖥️ CLI / Handlers<br/><i>Entrada del usuario</i>"]
        Controller["🎮 Controller<br/><i>Orquesta la entrada</i>"]
        Repository["🗄️ Repository PostgreSQL<br/><i>Accede a la BD</i>"]
        DI["⚙️ DependencyContainer<br/><i>Cablea todo</i>"]
        Menu["📋 MenuOption<br/><i>Define opciones del menú</i>"]
        Exception["⚠️ PersistenceException<br/><i>Errores de BD</i>"]
    end

    subgraph "🟢 Capa de Aplicación (Intermedia)"
        PortIn["📥 Ports IN (Use Cases)<br/><i>Interfaces que exponen<br/>operaciones al exterior</i>"]
        Service["🔧 Services<br/><i>Implementan los Use Cases</i>"]
        PortOut["📤 Ports OUT<br/><i>Interfaces que definen<br/>acceso a datos</i>"]
    end

    subgraph "🟡 Capa de Dominio (Centro)"
        Model["📦 ClienteModel<br/><i>Entidad principal</i>"]
        VO["🏷️ Value Objects<br/><i>ClienteId, ClienteName,<br/>ClienteCiudad, etc.</i>"]
        DomainEx["❌ Domain Exceptions<br/><i>Errores de negocio</i>"]
    end

    CLI --> Controller
    Controller --> PortIn
    PortIn -.->|"implementa"| Service
    Service --> PortOut
    PortOut -.->|"implementa"| Repository
    Repository --> Model
    DI -->|"cablea todo"| Controller
    DI -->|"cablea todo"| Service
    Model --> VO
    Model --> DomainEx
```

### 2.2 Definiciones de los Componentes

#### 📥 Port IN (Puerto de Entrada / Use Case)

**¿Qué es?** Una **interfaz** que define las operaciones que la aplicación ofrece al mundo exterior. Son los "puntos de entrada" a la lógica de negocio.

**¿Quién la usa?** La capa de **infraestructura** (Controller) llama a los ports IN.

**¿Quién la implementa?** La capa de **aplicación** (Service) implementa la interfaz.

**Ejemplo en el proyecto:**
```java
// Port IN - Define QUÉ se puede hacer
public interface GetAllNombresUseCase {
    List<String> execute();
}
```

**Analogía:** Es como el menú de un restaurante. Define qué platos están disponibles (operaciones), pero no dice cómo se cocinan (implementación).

---

#### 📤 Port OUT (Puerto de Salida)

**¿Qué es?** Una **interfaz** que define las operaciones que la aplicación necesita del mundo exterior (como acceder a datos). Son los "puntos de salida" hacia infraestructura.

**¿Quién la usa?** La capa de **aplicación** (Service) llama a los ports OUT.

**¿Quién la implementa?** La capa de **infraestructura** (Repository) implementa la interfaz.

**Ejemplo en el proyecto:**
```java
// Port OUT - Define QUÉ datos necesita la app
public interface GetAllNombresPort {
    List<String> getAllNombres();
}
```

**Analogía:** Es como una lista de ingredientes que el chef necesita. El chef (Service) pide ingredientes a través de la lista (Port OUT), sin saber si vienen de un supermercado o de un huerto (Repository).

---

#### 🔧 Service (Servicio de Aplicación)

**¿Qué es?** La **implementación concreta** de un Port IN (Use Case). Contiene la lógica de orquestación: coordina llamadas a ports OUT, aplica reglas de negocio, etc.

**Ejemplo en el proyecto:**
```java
// Service - Implementa el Use Case usando el Port OUT
@RequiredArgsConstructor
public class GetAllNombresService implements GetAllNombresUseCase {
    private final GetAllNombresPort getAllNombresPort;

    @Override
    public List<String> execute() {
        return getAllNombresPort.getAllNombres();
    }
}
```

**Analogía:** Es el chef del restaurante. Recibe la orden del menú (Port IN), usa los ingredientes (Port OUT) y prepara el plato.

---

#### Diferencia clave entre Port IN y Port OUT

```mermaid
graph LR
    subgraph "DIRECCIÓN del flujo"
        A["🖥️ Usuario / CLI"] -->|"llama"| B["📥 Port IN"]
        B -->|"implementado por"| C["🔧 Service"]
        C -->|"llama"| D["📤 Port OUT"]
        D -->|"implementado por"| E["🗄️ Repository"]
        E -->|"consulta"| F["🐘 PostgreSQL"]
    end

    style B fill:#4CAF50,color:#fff
    style D fill:#2196F3,color:#fff
```

| Aspecto | Port IN (Use Case) | Port OUT |
|---------|-------------------|----------|
| **Dirección** | Hacia adentro (exterior → aplicación) | Hacia afuera (aplicación → infraestructura) |
| **Definido en** | Capa de Aplicación | Capa de Aplicación |
| **Implementado por** | Service (Aplicación) | Repository (Infraestructura) |
| **Usado por** | Controller (Infraestructura) | Service (Aplicación) |
| **Ejemplo** | `GetAllNombresUseCase` | `GetAllNombresPort` |
| **Propósito** | "¿Qué puede hacer el sistema?" | "¿Qué datos necesita el sistema?" |

> [!TIP]
> La regla de oro es: **las dependencias siempre apuntan hacia adentro**. La infraestructura depende de la aplicación, y la aplicación depende del dominio. Nunca al revés.

---

### 2.3 Estructura de Paquetes del Proyecto

```
src/main/java/com/rabb/clientsmanagenment/
├── domain/                          ← 🟡 CAPA DE DOMINIO
│   ├── model/
│   │   └── ClienteModel.java           ← Entidad principal
│   ├── valueobject/
│   │   ├── ClienteId.java               ← Value Object (valida UUID)
│   │   ├── ClienteName.java             ← Value Object
│   │   ├── ClienteCiudad.java           ← Value Object
│   │   ├── ClienteEmail.java            ← Value Object
│   │   └── ...
│   └── exception/
│       ├── InvalidClienteIdException.java
│       └── ...
│
├── application/                     ← 🟢 CAPA DE APLICACIÓN
│   ├── port/
│   │   ├── in/                          ← 📥 Ports IN (Use Cases)
│   │   │   ├── GetAllNombresUseCase.java    ← ✨ NUEVO
│   │   │   ├── GetClientesByNombreUseCase.java ← ✨ NUEVO
│   │   │   ├── GetAllCiudadesUseCase.java
│   │   │   ├── CreateClienteUseCase.java
│   │   │   └── ...
│   │   └── out/                         ← 📤 Ports OUT
│   │       ├── GetAllNombresPort.java       ← ✨ NUEVO
│   │       ├── GetClientesByNombrePort.java ← ✨ NUEVO
│   │       ├── GetAllCiudadesPort.java
│   │       ├── SaveClientePort.java
│   │       └── ...
│   └── service/                         ← 🔧 Services
│       ├── GetAllNombresService.java        ← ✨ NUEVO
│       ├── GetClientesByNombreService.java  ← ✨ NUEVO
│       ├── GetAllCiudadesService.java
│       ├── CreateClienteService.java
│       └── ...
│
└── infrastructure/                  ← 🔵 CAPA DE INFRAESTRUCTURA
    ├── adapter/
    │   └── persistence/
    │       ├── repository/
    │       │   └── ClienteRepositoryPostgreSQL.java  ← 📝 MODIFICADO
    │       ├── exception/
    │       │   └── PersistenceException.java         ← 📝 MODIFICADO
    │       └── ...
    ├── entrypoint/desktop/
    │   ├── cli/
    │   │   ├── ClienteManagementCli.java              ← 📝 MODIFICADO
    │   │   ├── handler/
    │   │   │   ├── FindClienteByNombreHandler.java    ← ✨ NUEVO
    │   │   │   ├── CreateClienteHandler.java          ← 📝 MODIFICADO
    │   │   │   └── ...
    │   │   ├── menu/
    │   │   │   └── MenuOption.java                    ← 📝 MODIFICADO
    │   │   └── io/
    │   │       ├── ConsoleIO.java
    │   │       └── ClienteResponsePrinter.java
    │   ├── controller/
    │   │   └── ClienteController.java                 ← 📝 MODIFICADO
    │   └── dto/
    │       └── ...
    └── config/
        └── DependencyContainer.java                   ← 📝 MODIFICADO
```

> ✨ = Archivo nuevo | 📝 = Archivo modificado

---

## 3. Resumen de Archivos

### Funcionalidad 1: Búsqueda por Nombre — Archivos Nuevos (7 archivos)

| # | Archivo | Capa | Propósito |
|---|---------|------|-----------|
| 1 | `GetAllNombresPort.java` | Aplicación (Port OUT) | Contrato para obtener nombres únicos |
| 2 | `GetClientesByNombrePort.java` | Aplicación (Port OUT) | Contrato para obtener clientes por nombre |
| 3 | `GetAllNombresUseCase.java` | Aplicación (Port IN) | Caso de uso para listar nombres |
| 4 | `GetClientesByNombreUseCase.java` | Aplicación (Port IN) | Caso de uso para buscar por nombre |
| 5 | `GetAllNombresService.java` | Aplicación (Service) | Implementación del caso de uso de nombres |
| 6 | `GetClientesByNombreService.java` | Aplicación (Service) | Implementación del caso de uso de búsqueda |
| 7 | `FindClienteByNombreHandler.java` | Infraestructura (CLI) | Maneja la interacción con el usuario |

### Funcionalidades 1 y 2 — Archivos Modificados (7 archivos)

| # | Archivo | Capa | Tipo de cambio |
|---|---------|------|----------------|
| 1 | `ClienteRepositoryPostgreSQL.java` | Infraestructura (Persistence) | Se agregaron 2 queries SQL, 2 métodos y 2 interfaces |
| 2 | `PersistenceException.java` | Infraestructura (Persistence) | Se agregaron 2 constantes y 2 factory methods |
| 3 | `ClienteController.java` | Infraestructura (Controller) | Se agregaron 2 dependencias y 2 métodos |
| 4 | `MenuOption.java` | Infraestructura (CLI) | Se agregó la opción `FIND_BY_NOMBRE(8)` |
| 5 | `ClienteManagementCli.java` | Infraestructura (CLI) | Se registró el nuevo handler |
| 6 | `DependencyContainer.java` | Infraestructura (Config) | Se cablearon los nuevos componentes |
| 7 | `CreateClienteHandler.java` | Infraestructura (CLI) | Se agregó validación UUID con sugerencia |

---

## 4. Detalle de Archivos Creados (Búsqueda por Nombre)

---

### 4.1 Port OUT: `GetAllNombresPort.java`

**Ruta:** [GetAllNombresPort.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/out/GetAllNombresPort.java)

**¿Qué es?** Un puerto de salida (interfaz) que define el contrato para obtener todos los nombres distintos desde la base de datos.

**¿Por qué se creó?** En arquitectura hexagonal, la capa de aplicación no puede depender directamente del repositorio. Se necesita una interfaz (puerto) que la capa de infraestructura implemente. Es el análogo exacto de `GetAllCiudadesPort` pero para nombres.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import java.util.List;

public interface GetAllNombresPort {
    List<String> getAllNombres();
}
```

**Impacto:** Define el contrato que `ClienteRepositoryPostgreSQL` debe implementar. La capa de aplicación solo conoce esta interfaz, no la implementación concreta (PostgreSQL).

---

### 4.2 Port OUT: `GetClientesByNombrePort.java`

**Ruta:** [GetClientesByNombrePort.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/out/GetClientesByNombrePort.java)

**¿Qué es?** Un puerto de salida que define el contrato para obtener clientes filtrados por nombre.

**¿Por qué se creó?** Separa la lógica de negocio de la implementación de persistencia, permitiendo cambiar de PostgreSQL a otro motor sin afectar la capa de aplicación.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByNombrePort {
    List<ClienteModel> getByNombre(String nombre);
}
```

**Impacto:** El repositorio debe implementar este método. Retorna `ClienteModel` (entidad de dominio), no DTOs de persistencia.

---

### 4.3 Port IN (Use Case): `GetAllNombresUseCase.java`

**Ruta:** [GetAllNombresUseCase.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/in/GetAllNombresUseCase.java)

**¿Qué es?** Un puerto de entrada (caso de uso) que expone la operación de obtener nombres hacia la capa de infraestructura (controller).

**¿Por qué se creó?** Sigue el patrón existente del proyecto (ej: `GetAllCiudadesUseCase`). El controller solo conoce la interfaz del use case, no el servicio concreto.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import java.util.List;

public interface GetAllNombresUseCase {
    List<String> execute();
}
```

**Impacto:** El `ClienteController` depende de esta interfaz. Permite intercambiar la implementación del servicio sin modificar el controller.

---

### 4.4 Port IN (Use Case): `GetClientesByNombreUseCase.java`

**Ruta:** [GetClientesByNombreUseCase.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/port/in/GetClientesByNombreUseCase.java)

**¿Qué es?** Caso de uso para buscar clientes por nombre. Recibe un `String` con el nombre del cliente.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.port.in;

import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import java.util.List;

public interface GetClientesByNombreUseCase {
    List<ClienteModel> execute(String nombre);
}
```

**Decisión de diseño:** Se usa `String` en lugar de `ClienteName` como parámetro porque el nombre viene directamente de la lista de nombres de la BD (ya validado), evitando re-validar un dato que ya existe.

---

### 4.5 Service: `GetAllNombresService.java`

**Ruta:** [GetAllNombresService.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/service/GetAllNombresService.java)

**¿Qué es?** Implementación del caso de uso `GetAllNombresUseCase`. Delega al puerto de salida.

**¿Por qué se creó?** Sigue el patrón existente (ej: `GetAllCiudadesService`). Es el puente entre el Port IN y el Port OUT.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetAllNombresUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetAllNombresPort;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class GetAllNombresService implements GetAllNombresUseCase {
    private final GetAllNombresPort getAllNombresPort;

    @Override
    public List<String> execute() {
        return getAllNombresPort.getAllNombres();
    }
}
```

**Impacto:** Conecta el caso de uso con el repositorio a través del Port OUT. Usa `@RequiredArgsConstructor` de Lombok para inyección por constructor (patrón del proyecto).

---

### 4.6 Service: `GetClientesByNombreService.java`

**Ruta:** [GetClientesByNombreService.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/application/service/GetClientesByNombreService.java)

**¿Qué es?** Implementación del caso de uso `GetClientesByNombreUseCase`.

**Código completo:**
```java
package com.rabb.clientsmanagenment.application.service;

import com.rabb.clientsmanagenment.application.port.in.GetClientesByNombreUseCase;
import com.rabb.clientsmanagenment.application.port.out.GetClientesByNombrePort;
import com.rabb.clientsmanagenment.domain.model.ClienteModel;
import lombok.RequiredArgsConstructor;
import java.util.List;

@RequiredArgsConstructor
public class GetClientesByNombreService implements GetClientesByNombreUseCase {
    private final GetClientesByNombrePort getClientesByNombrePort;

    @Override
    public List<ClienteModel> execute(final String nombre) {
        return getClientesByNombrePort.getByNombre(nombre);
    }
}
```

---

### 4.7 Handler: `FindClienteByNombreHandler.java`

**Ruta:** [FindClienteByNombreHandler.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/handler/FindClienteByNombreHandler.java)

**¿Qué es?** El handler que maneja toda la interacción del usuario cuando selecciona la opción 8. Es la pieza central de la funcionalidad visible para el usuario.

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
public final class FindClienteByNombreHandler implements OperationHandler {

  private final ClienteController clienteController;
  private final ConsoleIO console;
  private final ClienteResponsePrinter printer;

  @Override
  public void handle() {
    // Paso 1: Obtener todos los nombres únicos de la BD
    final List<String> nombres = clienteController.getAllNombres();

    if (nombres.isEmpty()) {
      console.println("  No names found in the database.");
      return;
    }

    // Paso 2: Mostrar los nombres como menú numerado
    console.println();
    console.println("  ==========================================");
    console.println("    Available Names");
    console.println("  ==========================================");
    for (int i = 0; i < nombres.size(); i++) {
      console.printf("    [%d] %s%n", i + 1, nombres.get(i));
    }
    console.println("  ==========================================");

    // Paso 3: Leer la selección del usuario
    final int choice = console.readInt("\n  Select a name number: ");

    if (choice < 1 || choice > nombres.size()) {
      console.println("  Invalid selection. Please try again.");
      return;
    }

    // Paso 4: Obtener y mostrar los clientes con ese nombre
    final String selectedNombre = nombres.get(choice - 1);
    console.printf("%n  Clients with name: %s%n", selectedNombre);

    final List<ClienteResponse> clientes =
        clienteController.getClientesByNombre(selectedNombre);
    printer.printList(clientes);
  }
}
```

**Impacto:** Es el único archivo nuevo en la capa de infraestructura de entrada. Coordina:
- `clienteController.getAllNombres()` → para obtener la lista de nombres únicos
- `console.readInt()` → para leer la selección del usuario
- `clienteController.getClientesByNombre()` → para obtener los clientes filtrados
- `printer.printList()` → para mostrar los resultados (reutiliza el printer existente)

**Validaciones implementadas:**
- Si no hay nombres en la BD, muestra mensaje y retorna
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
         DeleteClientePort,
         GetAllCiudadesPort,
-        GetClientesByCiudadPort {
+        GetClientesByCiudadPort,
+        GetAllNombresPort,
+        GetClientesByNombrePort {
```

**¿Por qué?** El repositorio es la implementación concreta de los puertos de salida. Al implementar estas interfaces, cumple los contratos definidos en la capa de aplicación.

#### Cambio 2: Se agregaron 2 constantes SQL

```diff
+    private static final String SQL_SELECT_DISTINCT_NOMBRES =
+            "SELECT DISTINCT name FROM clientes WHERE name IS NOT NULL ORDER BY name ASC";
+
+    private static final String SQL_SELECT_BY_NOMBRE =
+            "SELECT id, name, email, password, role, status, created_at, updated_at, calle, barrio, ciudad " +
+                    "FROM clientes WHERE LOWER(name) = LOWER(?) ORDER BY name ASC";
```

**Detalles de los queries:**

| Query | Propósito | Detalles técnicos |
|-------|-----------|-------------------|
| `SQL_SELECT_DISTINCT_NOMBRES` | Obtiene nombres únicos | Usa `DISTINCT` para no repetir, filtra `NULL`, ordena alfabéticamente |
| `SQL_SELECT_BY_NOMBRE` | Filtra clientes por nombre | Usa `LOWER()` en ambos lados para búsqueda **case-insensitive**, ordena por nombre |

> [!TIP]
> Se usó `LOWER(name) = LOWER(?)` para que la búsqueda no sea sensible a mayúsculas/minúsculas. Si un cliente tiene "Juan" y otro "juan", ambos se encontrarán al buscar por cualquiera de las dos formas.

> [!NOTE]
> La cláusula `WHERE name IS NOT NULL` en `SQL_SELECT_DISTINCT_NOMBRES` evita que nombres nulos aparezcan en la lista de opciones del menú, previniendo errores en la selección del usuario.

#### Cambio 3: Se agregaron 2 métodos

```java
@Override
public List<String> getAllNombres() {
    try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_DISTINCT_NOMBRES)) {
        ResultSet rs = statement.executeQuery();
        List<String> nombres = new ArrayList<>();
        while (rs.next()) {
            nombres.add(rs.getString("name"));
        }
        return nombres;
    } catch (SQLException e) {
        throw PersistenceException.becauseFindAllNombresFailed(e);
    }
}

@Override
public List<ClienteModel> getByNombre(String nombre) {
    try (PreparedStatement statement = connection.prepareStatement(SQL_SELECT_BY_NOMBRE)) {
        statement.setString(1, nombre);
        ResultSet rs = statement.executeQuery();
        return ClientePersistenceMapper.fromResultSetToModelList(rs);
    } catch (SQLException e) {
        throw PersistenceException.becauseFindByNombreFailed(nombre, e);
    }
}
```

**Impacto:**
- `getAllNombres()` retorna `List<String>` (no value objects) porque son valores simples para mostrar en el menú
- `getByNombre()` reutiliza `ClientePersistenceMapper.fromResultSetToModelList()` existente para mapear el `ResultSet` a modelos de dominio
- Ambos manejan `SQLException` con la misma estrategia del proyecto: lo envuelven en `PersistenceException`

---

### 5.2 `PersistenceException.java`

**Ruta:** [PersistenceException.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/adapter/persistence/exception/PersistenceException.java)

**¿Qué se modificó?** Se agregaron 2 constantes de mensaje y 2 factory methods para manejar errores de las consultas de nombres.

```diff
+  private static final String MESSAGE_ALL_NOMBRES = "Failed to retrieve all nombres.";
+  private static final String MESSAGE_BY_NOMBRE = "Failed to retrieve clientes for nombre: '%s'.";
```

```diff
+  public static PersistenceException becauseFindAllNombresFailed(final Throwable cause) {
+    return new PersistenceException(MESSAGE_ALL_NOMBRES, cause);
+  }
+
+  public static PersistenceException becauseFindByNombreFailed(
+      final String nombre, final Throwable cause) {
+    return new PersistenceException(String.format(MESSAGE_BY_NOMBRE, nombre), cause);
+  }
```

**¿Por qué?** El proyecto usa el patrón **Factory Method** para crear excepciones con mensajes descriptivos. Cada operación de persistencia tiene su propio factory method con un mensaje específico que incluye contexto (como el nombre buscado).

**Impacto:** Permite que los errores de BD en las nuevas consultas tengan mensajes claros y consistentes con el resto del proyecto.

---

### 5.3 `ClienteController.java`

**Ruta:** [ClienteController.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/controller/ClienteController.java)

**¿Qué se modificó?**

#### Cambio 1: Se agregaron 2 nuevas dependencias

```diff
   private final GetAllCiudadesUseCase getAllCiudadesUseCase;
   private final GetClientesByCiudadUseCase getClientesByCiudadUseCase;
+  private final GetAllNombresUseCase getAllNombresUseCase;
+  private final GetClientesByNombreUseCase getClientesByNombreUseCase;
```

> [!WARNING]
> Al agregar campos al constructor (generado por `@RequiredArgsConstructor` de Lombok), **el orden de los parámetros cambió**. Esto requirió actualizar `DependencyContainer.java` para pasar los nuevos argumentos en el orden correcto.

#### Cambio 2: Se agregaron 2 métodos públicos

```java
public List<String> getAllNombres() {
    return getAllNombresUseCase.execute();
}

public List<ClienteResponse> getClientesByNombre(final String nombre) {
    final var clientes = getClientesByNombreUseCase.execute(nombre);
    return ClienteDesktopMapper.toResponseList(clientes);
}
```

**Impacto:**
- `getAllNombres()` retorna `List<String>` directamente (no necesita mapeo a DTO)
- `getClientesByNombre()` usa `ClienteDesktopMapper.toResponseList()` existente para convertir `ClienteModel` → `ClienteResponse`
- **Se reutiliza código existente** en lugar de crear nuevos mappers

---

### 5.4 `MenuOption.java`

**Ruta:** [MenuOption.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/menu/MenuOption.java)

**¿Qué se modificó?** Se agregó una nueva constante al enum.

```diff
   FIND_BY_CIUDAD(7, "Find clients by city"),
+  FIND_BY_NOMBRE(8, "Find clients by name"),
   EXIT(0, "Exit");
```

**¿Por qué?** El enum `MenuOption` controla todas las opciones del menú. Cada opción tiene un número y una descripción. El menú se renderiza automáticamente iterando sobre `MenuOption.values()`.

**Impacto:**
- El menú ahora muestra `[8] Find clients by name` automáticamente
- `MenuOption.fromNumber(8)` ahora retorna `Optional.of(FIND_BY_NOMBRE)`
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
    [8] Find clients by name
    [0] Exit
  ==========================================
```

---

### 5.5 `ClienteManagementCli.java`

**Ruta:** [ClienteManagementCli.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/ClienteManagementCli.java)

**¿Qué se modificó?** Se registró el nuevo handler en el mapa de handlers.

```diff
     handlers.put(MenuOption.FIND_BY_CIUDAD,  new FindClienteByCiudadHandler(clienteController, console, printer));
+    handlers.put(MenuOption.FIND_BY_NOMBRE,  new FindClienteByNombreHandler(clienteController, console, printer));
     return handlers;
```

**Impacto:** Cuando el usuario selecciona la opción 8, el `runLoop` encuentra el handler correspondiente y ejecuta `FindClienteByNombreHandler.handle()`.

---

### 5.6 `DependencyContainer.java`

**Ruta:** [DependencyContainer.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/config/DependencyContainer.java)

**¿Qué se modificó?** Se cablearon los nuevos use cases y se pasaron al constructor del controller.

#### Cambio 1: Se instanciaron los nuevos servicios

```diff
         final GetClientesByCiudadUseCase getClientesByCiudadUseCase =
                 new GetClientesByCiudadService(clienteRepository);
+
+        final GetAllNombresUseCase getAllNombresUseCase =
+                new GetAllNombresService(clienteRepository);
+
+        final GetClientesByNombreUseCase getClientesByNombreUseCase =
+                new GetClientesByNombreService(clienteRepository);
```

**Detalle:** Ambos servicios reciben `clienteRepository` como dependencia porque es el mismo repositorio el que implementa los nuevos ports (`GetAllNombresPort` y `GetClientesByNombrePort`).

#### Cambio 2: Se actualizó el constructor del controller

```diff
         this.clienteController =
                 new ClienteController(
                         createClienteUseCase,
                         updateClienteUseCase,
                         deleteClienteUseCase,
                         getClienteByIdUseCase,
                         getAllClientesUseCase,
                         loginUseCase,
                         getAllCiudadesUseCase,
-                        getClientesByCiudadUseCase);
+                        getClientesByCiudadUseCase,
+                        getAllNombresUseCase,
+                        getClientesByNombreUseCase);
```

**Impacto:** Este es el archivo que "conecta" todo. Sin estos cambios, los nuevos servicios no estarían disponibles para el controller.

---

### 5.7 `CreateClienteHandler.java` (Validación de ID)

**Ruta:** [CreateClienteHandler.java](file:///Volumes/ADATA%20SD620/Programacion%207.0/hector-proyects/users-management-desktop-hexagonal-ddd/src/main/java/com/rabb/clientsmanagenment/infrastructure/entrypoint/desktop/cli/handler/CreateClienteHandler.java)

**¿Qué se modificó?** Se reemplazó la lectura directa del ID por un método de validación en bucle que verifica el formato UUID.

#### Cambio 1: Se reemplazó la línea de lectura del ID

```diff
-    final String id = console.readRequired("ID                              : ");
+    final String id = readValidUuid();
```

#### Cambio 2: Se agregó el método `readValidUuid()`

```java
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
```

#### Cambio 3: Se agregaron nuevos imports

```diff
+import com.rabb.clientsmanagenment.domain.valueobject.ClienteId;
+import java.util.UUID;
```

**¿Cómo funciona?**

```mermaid
flowchart TD
    A["🚀 Inicio: El usuario elige Crear Cliente"] --> B["🎲 Generar UUID sugerido<br/><code>ClienteId.nextId()</code>"]
    B --> C["📺 Mostrar UUID sugerido<br/>y formato esperado"]
    C --> D["⌨️ Pedir ID al usuario<br/><code>readRequired()</code>"]
    D --> E{"🔍 ¿Es UUID válido?<br/><code>UUID.fromString(input)</code>"}
    E -->|"✅ Sí"| F["✅ Retornar ID válido<br/>Continuar con Name, Email, etc."]
    E -->|"❌ No"| G["⚠️ Mostrar error:<br/>Invalid UUID format"]
    G --> H["📺 Volver a mostrar<br/>UUID sugerido"]
    H --> D

    style A fill:#4CAF50,color:#fff
    style E fill:#FF9800,color:#fff
    style F fill:#2196F3,color:#fff
    style G fill:#f44336,color:#fff
```

**Detalles técnicos:**

| Aspecto | Detalle |
|---------|---------|
| **Generación de UUID sugerido** | Usa `ClienteId.nextId()` que internamente llama a `UUID.randomUUID()` |
| **Validación** | Usa `UUID.fromString(input)` de la librería estándar de Java |
| **Formato esperado** | `xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx` (UUID v4, 36 caracteres con guiones) |
| **Bucle** | `while(true)` — No sale hasta que el usuario ingrese un UUID válido |
| **Consistencia** | Usa la misma validación que `ClienteId` (value object del dominio) |

> [!IMPORTANT]
> Se eligió validar con `UUID.fromString()` directamente en el handler en lugar de instanciar `ClienteId` porque el objetivo es validar **solo el formato** antes de continuar pidiendo los demás campos. La validación completa del dominio (incluyendo duplicados) se realiza después cuando se invoca `createCliente()`.

**Impacto:** El usuario ya no puede ingresar un ID con formato inválido durante la creación. El sistema le guía mostrando el formato y un UUID sugerido que puede copiar y pegar.

---

## 6. Diagramas de Flujo Completos

### 6.1 Flujo de Búsqueda por Nombre (Opción 8)

```mermaid
sequenceDiagram
    participant U as 👤 Usuario
    participant CLI as 🖥️ ClienteManagementCli
    participant H as 📋 FindClienteByNombreHandler
    participant C as 🎮 ClienteController
    participant S1 as 🔧 GetAllNombresService
    participant S2 as 🔧 GetClientesByNombreService
    participant R as 🗄️ ClienteRepositoryPostgreSQL
    participant DB as 🐘 PostgreSQL

    U->>CLI: Selecciona opción [8]
    CLI->>H: handle()

    Note over H,DB: Paso 1: Obtener nombres únicos
    H->>C: getAllNombres()
    C->>S1: execute()
    S1->>R: getAllNombres()
    R->>DB: SELECT DISTINCT name FROM clientes<br/>WHERE name IS NOT NULL ORDER BY name ASC
    DB-->>R: ResultSet con nombres
    R-->>S1: List de String
    S1-->>C: List de String
    C-->>H: List de String

    H->>U: Muestra lista numerada de nombres

    U->>H: Selecciona número de nombre

    Note over H,DB: Paso 2: Obtener clientes con ese nombre
    H->>C: getClientesByNombre("Juan")
    C->>S2: execute("Juan")
    S2->>R: getByNombre("Juan")
    R->>DB: SELECT ... WHERE LOWER(name) = LOWER('Juan')<br/>ORDER BY name ASC
    DB-->>R: ResultSet con clientes
    R-->>S2: List de ClienteModel
    S2-->>C: List de ClienteModel
    C-->>H: List de ClienteResponse

    H->>U: Muestra información completa de cada cliente
```

### 6.2 Flujo de Validación de ID en Creación (Opción 3)

```mermaid
sequenceDiagram
    participant U as 👤 Usuario
    participant H as 📋 CreateClienteHandler
    participant VO as 🏷️ ClienteId (Value Object)

    U->>H: Selecciona opción [3] Create client
    H->>VO: ClienteId.nextId()
    VO-->>H: UUID generado (ej: "a1b2c3d4-...")

    H->>U: "Suggested ID: a1b2c3d4-..."
    H->>U: "(Format: UUID, e.g. xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)"

    loop Hasta que el ID sea válido
        H->>U: "ID: "
        U->>H: Ingresa ID (ej: "hola123")
        H->>H: UUID.fromString("hola123") → ❌ IllegalArgumentException
        H->>U: "Invalid UUID format. Please enter a valid UUID."
        H->>U: "Suggested ID: a1b2c3d4-..."
    end

    U->>H: Ingresa UUID válido (ej: "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    H->>H: UUID.fromString(...) → ✅ Válido

    Note over H,U: Continúa con el resto de campos
    H->>U: "Name: "
    H->>U: "Email: "
    H->>U: "Password: "
    H->>U: ... (demás campos)
```

---

## 7. Comparación: Búsqueda por Ciudad vs. Búsqueda por Nombre

Ambas funcionalidades siguen el **mismo patrón arquitectónico**, lo que demuestra la consistencia del diseño:

```mermaid
graph LR
    subgraph "🏙️ Búsqueda por Ciudad (Opción 7)"
        C_PI["GetAllCiudadesUseCase<br/>GetClientesByCiudadUseCase"]
        C_PO["GetAllCiudadesPort<br/>GetClientesByCiudadPort"]
        C_SV["GetAllCiudadesService<br/>GetClientesByCiudadService"]
        C_HD["FindClienteByCiudadHandler"]
    end

    subgraph "👤 Búsqueda por Nombre (Opción 8)"
        N_PI["GetAllNombresUseCase<br/>GetClientesByNombreUseCase"]
        N_PO["GetAllNombresPort<br/>GetClientesByNombrePort"]
        N_SV["GetAllNombresService<br/>GetClientesByNombreService"]
        N_HD["FindClienteByNombreHandler"]
    end

    style C_PI fill:#4CAF50,color:#fff
    style C_PO fill:#2196F3,color:#fff
    style C_SV fill:#FF9800,color:#fff
    style C_HD fill:#9C27B0,color:#fff
    style N_PI fill:#4CAF50,color:#fff
    style N_PO fill:#2196F3,color:#fff
    style N_SV fill:#FF9800,color:#fff
    style N_HD fill:#9C27B0,color:#fff
```

| Aspecto | Búsqueda por Ciudad | Búsqueda por Nombre |
|---------|---------------------|---------------------|
| **Opción del menú** | `[7]` | `[8]` |
| **SQL DISTINCT** | `SELECT DISTINCT ciudad ...` | `SELECT DISTINCT name ...` |
| **SQL filtrado** | `WHERE LOWER(ciudad) = LOWER(?)` | `WHERE LOWER(name) = LOWER(?)` |
| **Port IN (lista)** | `GetAllCiudadesUseCase` | `GetAllNombresUseCase` |
| **Port IN (búsqueda)** | `GetClientesByCiudadUseCase` | `GetClientesByNombreUseCase` |
| **Port OUT (lista)** | `GetAllCiudadesPort` | `GetAllNombresPort` |
| **Port OUT (búsqueda)** | `GetClientesByCiudadPort` | `GetClientesByNombrePort` |
| **Service (lista)** | `GetAllCiudadesService` | `GetAllNombresService` |
| **Service (búsqueda)** | `GetClientesByCiudadService` | `GetClientesByNombreService` |
| **Handler** | `FindClienteByCiudadHandler` | `FindClienteByNombreHandler` |
| **Título del menú** | "Available Cities" | "Available Names" |

---

## 8. Patrón de Capas Seguido

Cada capa tiene una responsabilidad específica y los cambios se distribuyeron así:

```mermaid
graph LR
    subgraph "Dominio (SIN CAMBIOS)"
        D["ClienteModel<br/>ClienteId (nextId reutilizado)<br/>ClienteName"]
    end

    subgraph "Aplicación"
        PI["Ports IN<br/>• GetAllNombresUseCase ✨<br/>• GetClientesByNombreUseCase ✨"]
        PO["Ports OUT<br/>• GetAllNombresPort ✨<br/>• GetClientesByNombrePort ✨"]
        SV["Services<br/>• GetAllNombresService ✨<br/>• GetClientesByNombreService ✨"]
    end

    subgraph "Infraestructura"
        CT["Controller 📝"]
        RP["Repository 📝"]
        HD["FindClienteByNombreHandler ✨"]
        CH["CreateClienteHandler 📝"]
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
    CH --> D
    CL --> HD
    DC --> CT
    DC --> SV
    RP --> D
```

> ✨ = Archivo nuevo | 📝 = Archivo modificado

> [!IMPORTANT]
> Todos los cambios se implementaron respetando la **dirección de dependencias**: las capas externas dependen de las internas, nunca al revés. La capa de dominio no fue modificada — solo se **reutilizó** el método `ClienteId.nextId()` existente para la validación del ID.

---

## 9. Cómo Compilar y Probar

```bash
# Reconstruir la imagen Docker con los nuevos cambios
make build

# Ejecutar el entorno de clientes
make run-clients
```

Al ejecutar, el menú mostrará la nueva opción `[8] Find clients by name`. Al seleccionarla, se listarán los nombres disponibles y podrás elegir uno para ver los clientes con ese nombre.

Para probar la validación del ID, selecciona la opción `[3] Create client`. El sistema te mostrará un UUID sugerido y no te dejará avanzar hasta que ingreses un UUID con formato válido.

---

## 10. Ejemplos de Ejecución Esperada

### 10.1 Búsqueda por Nombre (Opción 8)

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
    [8] Find clients by name
    [0] Exit
  ==========================================

  Option: 8

  ==========================================
    Available Names
  ==========================================
    [1] Ana
    [2] Carlos
    [3] Juan
    [4] María
  ==========================================

  Select a name number: 3

  Clients with name: Juan

  Total: 2 cliente(s)
----------------------------------------------------
  ID         : abc-123-def-456-ghi
  Name       : Juan
  Email      : juan.perez@email.com
  Role       : MEMBER
  Status     : ACTIVE
  Calle      : Calle 50
  Barrio     : El Poblado
  Ciudad     : Medellín
----------------------------------------------------
  ID         : xyz-789-uvw-012-rst
  Name       : Juan
  Email      : juan.garcia@email.com
  Role       : ADMIN
  Status     : ACTIVE
  Calle      : Carrera 7
  Barrio     : Chapinero
  Ciudad     : Bogotá
----------------------------------------------------
```

### 10.2 Validación de ID en Creación (Opción 3)

```
  Option: 3

  Suggested ID: f47ac10b-58cc-4372-a567-0e02b2c3d479
  (Format: UUID, e.g. xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx)
ID                              : hola123
  Invalid UUID format. Please enter a valid UUID.
  Suggested ID: f47ac10b-58cc-4372-a567-0e02b2c3d479
ID                              : 12345
  Invalid UUID format. Please enter a valid UUID.
  Suggested ID: f47ac10b-58cc-4372-a567-0e02b2c3d479
ID                              : f47ac10b-58cc-4372-a567-0e02b2c3d479
Name                            : Juan Pérez
Email                           : juan@email.com
Password                        : ********
Role (ADMIN / MEMBER / REVIEWER): MEMBER
Status (ACTIVE / INACTIVE...)   : ACTIVE
Calle                           : Calle 50
Barrio                          : El Poblado
Ciudad                          : Medellín

  Cliente created successfully.
----------------------------------------------------
  ID         : f47ac10b-58cc-4372-a567-0e02b2c3d479
  Name       : Juan Pérez
  Email      : juan@email.com
  ...
----------------------------------------------------
```

### 10.3 Caso especial: No hay nombres en la BD

```
  Option: 8
  No names found in the database.
```

### 10.4 Caso especial: Selección fuera de rango

```
  Option: 8

  ==========================================
    Available Names
  ==========================================
    [1] Ana
    [2] Carlos
  ==========================================

  Select a name number: 99
  Invalid selection. Please try again.
```

---

## 11. Glosario de Conceptos de Arquitectura

| Concepto | Definición | Ejemplo en el proyecto |
|----------|-----------|----------------------|
| **Port IN** | Interfaz que define qué operaciones ofrece el sistema al exterior | `GetAllNombresUseCase` |
| **Port OUT** | Interfaz que define qué datos necesita el sistema del exterior | `GetAllNombresPort` |
| **Service** | Implementación de un Port IN, orquesta la lógica de aplicación | `GetAllNombresService` |
| **Handler** | Componente de infraestructura que maneja la interacción con el usuario | `FindClienteByNombreHandler` |
| **Controller** | Puente entre handlers y use cases, traduce DTOs | `ClienteController` |
| **Repository** | Implementación de Ports OUT, accede a la base de datos | `ClienteRepositoryPostgreSQL` |
| **Value Object** | Objeto inmutable que representa un concepto del dominio con validación | `ClienteId` (valida formato UUID) |
| **Factory Method** | Patrón que usa métodos estáticos para crear objetos con contexto | `PersistenceException.becauseFindByNombreFailed()` |
| **DependencyContainer** | Clase que instancia y cablea todas las dependencias manualmente (sin framework DI) | `DependencyContainer` |
| **DTO** | Objeto de transferencia de datos entre capas | `ClienteResponse`, `CreateClienteRequest` |
| **DDD** | Domain-Driven Design, diseño guiado por el dominio de negocio | Uso de Value Objects, modelos ricos, excepciones de dominio |
| **Use Case** | Sinónimo de Port IN, representa una acción que el sistema puede ejecutar | `GetClientesByNombreUseCase` |

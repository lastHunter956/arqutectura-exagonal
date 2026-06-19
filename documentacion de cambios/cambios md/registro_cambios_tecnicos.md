# Documentación de Cambios - Sistema de Gestión de Usuarios y Clientes

Este documento detalla los problemas técnicos identificados, su análisis de causa raíz y las soluciones implementadas durante la sesión del 17 de junio de 2026.

---

## 1. Problema de Persistencia: Tipos ENUM en PostgreSQL

### **Falla Reportada**
Error al guardar usuarios/clientes: `Unexpected error: Failed to save user with ID: '...'`.

### **Análisis de Causa Raíz**
PostgreSQL utiliza un sistema de tipos estrictos. Las columnas `role` y `status` están definidas como tipos `ENUM` personalizados (`user_role`, `cliente_role`, etc.). El controlador JDBC de PostgreSQL no realiza una conversión implícita automática de `java.lang.String` a estos tipos `ENUM` de base de datos, lo que resulta en un error de "mismatch de tipos".

### **Solución Implementada**
1.  **Casteo Explícito en SQL:** Se actualizaron las sentencias `INSERT` y `UPDATE` en `UserRepositoryPostgreSQL` y `ClienteRepositoryPostgreSQL` para incluir el operador de casteo de PostgreSQL (`::`).
    *   Ejemplo: `role = ?::user_role`.
2.  **Uso de `Types.OTHER` en JDBC:** Se modificó el código Java para utilizar `statement.setObject(index, value, Types.OTHER)` al pasar parámetros de tipo ENUM. Esta es la práctica recomendada para que el Driver JDBC maneje tipos definidos por el usuario.

---

## 2. Validación de Identificadores (UserId / ClienteId)

### **Falla Reportada**
Inconsistencia al manejar IDs manuales (ej: "123") y errores de persistencia relacionados.

### **Análisis de Causa Raíz**
Aunque la base de datos utiliza `VARCHAR(36)`, el diseño del sistema está orientado a identificadores únicos universales (UUID). La falta de validación en la capa de dominio permitía que cadenas malformadas llegaran a la base de datos, causando fallas en índices o restricciones de integridad no detectadas preventivamente.

### **Solución Implementada**
1.  **Validación de Formato UUID:** Se actualizaron los Value Objects `UserId` y `ClienteId` para incluir una validación estricta mediante `UUID.fromString()`.
2.  **Mensajería de Error Clara:** Se añadieron excepciones específicas (`InvalidUserIdException`, `InvalidClienteIdException`) que informan al usuario si el ID proporcionado no cumple con el estándar UUID.
3.  **Método Factory:** Se añadió `nextId()` para facilitar la generación segura de identificadores desde la lógica de negocio.

---

## 3. Bug de Estado "PENDING" Forzado en Clientes

### **Falla Reportada**
Al crear un cliente con estado `ACTIVE`, el sistema lo guardaba y mostraba siempre como `PENDING`.

### **Análisis de Causa Raíz**
1.  **Error en el Modelo:** El método `ClienteModel.create` que recibía el parámetro `status` ignoraba dicho parámetro en su implementación interna, usando `ClienteStatus.PENDING` de forma estática (Hardcoded).
2.  **Error en el Mapper:** El `ClienteApplicationMapper` no estaba pasando el estado desde el comando de creación al modelo.

### **Solución Implementada**
1.  **Corrección de Lógica en el Dominio:** Se corrigió el método factory en `ClienteModel` para asignar correctamente el parámetro `status`.
2.  **Actualización del Mapper:** Se modificó el flujo de mapeo para asegurar que el estado capturado en la UI viaje a través de todas las capas hasta la persistencia.

---

## 4. Infraestructura y Automatización (Makefile & Docker)

### **Mejoras y Correcciones**
1.  **Comando `make run-clients`:** Se creó un nuevo objetivo en el `Makefile` para permitir la ejecución directa del módulo de clientes sin necesidad de recordar parámetros largos de Java/Docker.
2.  **Corrección de Sintaxis Makefile:** Se arregló un error de indentación (espacios vs tabuladores) que impedía la ejecución de comandos.
3.  **Gestión de Conectividad:** Se añadió un retardo (`sleep 5`) en el lanzamiento de los sistemas para dar tiempo a que PostgreSQL complete su inicialización interna, evitando errores de "Connection Refused".
4.  **Soporte de Variables de Entorno:** Se verificó que `AppProperties.java` priorice variables de entorno (`DB_HOST`), permitiendo que el sistema use `localhost` en desarrollo local y `db` dentro de Docker sin cambiar archivos de configuración.

---

## Estado Final
El sistema es ahora más robusto, valida correctamente los datos de entrada y permite una gestión completa tanto de usuarios como de clientes respetando sus estados y roles.

**Documentado por:** Jesus Martinez
**Fecha:** 17 de Junio, 2026

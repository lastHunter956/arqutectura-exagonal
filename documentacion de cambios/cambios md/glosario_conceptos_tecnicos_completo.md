# Documentación Técnica y Glosario Completo de Conceptos del Proyecto

Esta documentación tiene como objetivo explicar en detalle todos los términos técnicos, patrones de diseño, componentes arquitectónicos, librerías, y recursos de infraestructura utilizados en el proyecto. Sirve como guía de referencia para entender a fondo la arquitectura, el flujo de datos, el empaquetado y la infraestructura de ejecución contenerizada del sistema.

---

## Índice
1. [Arquitectura Limpia y Diseño Guiado por el Dominio (DDD)](#1-arquitectura-limpia-y-diseño-guiado-por-el-dominio-ddd)
2. [Componentes del Dominio (Domain Layer)](#2-componentes-del-dominio-domain-layer)
3. [Componentes de la Aplicación (Application Layer)](#3-componentes-de-la-aplicación-application-layer)
4. [Componentes de Infraestructura (Infrastructure Layer)](#4-componentes-de-infraestructura-infrastructure-layer)
5. [Persistencia y Base de Datos (PostgreSQL & JDBC)](#5-persistencia-y-base-de-datos-postgresql--jdbc)
6. [Infraestructura de Comunicaciones (SMTP & Email)](#6-infraestructura-de-comunicaciones-smtp--email)
7. [Construcción y Dependencias (Maven & Libraries)](#7-construcción-y-dependencias-maven--libraries)
8. [Contenerización y Despliegue (Docker & Docker Compose)](#8-contenerización-y-despliegue-docker--docker-compose)

---

## 1. Arquitectura Limpia y Diseño Guiado por el Dominio (DDD)

### 1.1. Arquitectura Hexagonal (Puertos y Adaptadores)
*   **¿Qué es?**  
    Es un patrón de arquitectura de software creado por Alistair Cockburn que promueve la separación de responsabilidades dividiendo la aplicación en un interior (núcleo o Dominio) y un exterior (Infraestructura). La interacción entre ambos lados se realiza estrictamente a través de interfaces llamadas **Puertos**, cuyas implementaciones se denominan **Adaptadores**.
*   **¿Por qué y para qué se usa?**  
    Se usa para aislar las reglas de negocio de la base de datos (PostgreSQL), la interfaz de usuario (Consola CLI) y servicios externos (SMTP para emails). Así, la lógica central no sabe ni le importa con qué tecnologías externas interactúa.
*   **Impacto en el proyecto:**  
    Garantiza que la aplicación sea altamente mantenible, extensible y testeable. Si en el futuro se decide cambiar la CLI por una API REST, o cambiar PostgreSQL por MongoDB, la lógica de negocio en el dominio y la aplicación permanecerá intacta, requiriendo solo nuevos adaptadores.

### 1.2. Diseño Guiado por el Dominio (DDD - Domain-Driven Design)
*   **¿Qué es?**  
    Es un enfoque de desarrollo de software centrado en modelar el software de acuerdo a las reglas y jerga del dominio de negocio (lenguaje ubicuo). Divide el sistema en contextos delimitados (Bounded Contexts) y agrupa conceptos en entidades, objetos de valor y agregados.
*   **¿Por qué y para qué se usa?**  
    Se utiliza para organizar el código reflejando fielmente las reglas de negocio de los clientes (`com.rabb.clientsmanagenment`) y los usuarios administradores (`com.jcaa.usersmanagement`).
*   **Impacto en el proyecto:**  
    Evita la creación de un "modelo anémico" (clases con solo getters y setters sin lógica). El código es fácil de entender para desarrolladores y expertos del negocio por igual, reduciendo errores semánticos y asegurando que las reglas del negocio se validen en el lugar correcto (el núcleo).

### 1.3. Capas de la Arquitectura (Layers)
El proyecto se divide estrictamente en tres capas fundamentales:
*   **Domain (Dominio):** El núcleo puro de negocio. No depende de ningún framework, base de datos ni librería externa (excepto librerías básicas de Java o anotaciones de validación estándar).
*   **Application (Aplicación):** Coordina los procesos y define qué puede hacer el sistema (casos de uso). Conecta el dominio con los puertos.
*   **Infrastructure (Infraestructura):** La capa más externa. Contiene las implementaciones tecnológicas concretas (PostgreSQL, JavaMail, consola CLI, configuración de base de datos y contenedores).

---

## 2. Componentes del Dominio (Domain Layer)

### 2.1. Entidades (Entities)
*   **¿Qué es?**  
    Clases que representan objetos de negocio que poseen una identidad única y continua a lo largo del tiempo, más allá de los cambios en sus atributos.
*   **¿Por qué y para qué se usa?**  
    Se utiliza en `ClienteModel` y `UserModel` para representar a los clientes y usuarios del sistema. Cada uno tiene un ID único (`ClienteId`) que los distingue de los demás, incluso si tienen el mismo nombre o correo.
*   **Impacto en el proyecto:**  
    Permiten encapsular el comportamiento del negocio (como actualizar datos o cambiar de estado) y garantizan que los datos críticos de identidad del negocio permanezcan consistentes en memoria antes de persistirse.

### 2.2. Objetos de Valor (Value Objects)
*   **¿Qué es?**  
    Objetos que no tienen identidad propia y se definen exclusivamente por el valor de sus atributos. Son inmutables por definición.
*   **¿Por qué y para qué se usa?**  
    En lugar de usar tipos primitivos planos (`String` o `int`), se crearon clases especializadas en el dominio como `ClienteId.java`, `ClienteEmail.java`, `ClienteName.java`, `ClientePassword.java`, `ClienteCalle.java`, `ClienteBarrio.java` y `ClienteCiudad.java`.
*   **Impacto en el proyecto:**  
    Evitan la "obsesión por los primitivos" (*Primitive Obsession*). Cada objeto de valor es responsable de su propia auto-validación al instanciarse (por ejemplo, validar que `ClienteId` cumpla con el formato UUID válido o que `ClienteEmail` tenga una estructura de correo correcta). Esto garantiza que no existan entidades con datos inválidos dentro de la capa del dominio.

### 2.3. Eventos de Dominio (Domain Events)
*   **¿Qué es?**  
    Un evento de dominio representa un hecho relevante que ya ocurrió en el negocio (ej. "Cliente Creado", "Cliente Modificado"). Se nombran en tiempo pasado.
*   **¿Por qué y para qué se usa?**  
    Se implementan a través de `ClienteCreatedDomainEvent`, `ClienteUpdateDomainEvent` y `ClienteDeletedDomainEvent`. Cuando ocurre una acción importante en el servicio de aplicación, se publica este evento para notificar a otras partes del sistema interesadas de forma reactiva y desacoplada.
*   **Impacto en el proyecto:**  
    Permite un desacoplamiento temporal y espacial fuerte. Por ejemplo, al crear un cliente, el servicio de aplicación simplemente dispara un evento `ClienteCreatedDomainEvent`. Un escuchador de eventos (suscriptor) intercepta el evento y realiza el envío de un correo de bienvenida de forma asíncrona u organizada, sin que la lógica principal de creación tenga que depender directamente del servicio de email.

### 2.4. Publicador de Eventos de Dominio (DomainEventPublisher)
*   **¿Qué es?**  
    Una interfaz del dominio (o implementación en infraestructura) encargada de despachar los eventos a todos los suscriptores registrados.
*   **¿Por qué y para qué se usa?**  
    Definido en `DomainEventPublisher.java` y su implementación en infraestructura `LogDomainEventPublisher.java`.
*   **Impacto en el proyecto:**  
    Centraliza el flujo de notificaciones internas de cambios de estado, permitiendo auditorías sencillas (logs) y automatización de procesos secundarios sin acoplar el código.

---

## 3. Componentes de la Aplicación (Application Layer)

### 3.1. Casos de Uso / Puertos de Entrada (Inbound Ports / Use Cases)
*   **¿Qué es?**  
    Interfaces que definen las operaciones que el mundo exterior puede ejecutar sobre la aplicación.
*   **¿Por qué y para qué se usa?**  
    En el paquete `application/port/in`, clases como `CreateClienteUseCase.java`, `GetAllClienteUseCase.java` o `GetClientesByNombreUseCase.java` declaran firmas de métodos que exponen las capacidades del sistema.
*   **Impacto en el proyecto:**  
    Definen el límite de la aplicación. Cualquier entrada (una CLI de consola, una cola de mensajería o una interfaz web) debe usar estas interfaces para comunicarse con el núcleo, asegurando que todos sigan exactamente las mismas reglas de control del sistema.

### 3.2. Puertos de Salida (Outbound Ports)
*   **¿Qué es?**  
    Interfaces que definen las necesidades del núcleo hacia el mundo exterior, tales como guardar datos en un medio persistente o comunicarse con servicios externos.
*   **¿Por qué y para qué se usa?**  
    Clases como `SaveClientePort.java`, `DeleteClientePort.java` o `EmailSenderPort.java` en `application/port/out`. El núcleo los invoca cuando necesita delegar tareas como persistencia de datos o envío de emails a la capa de infraestructura.
*   **Impacto en el proyecto:**  
    Desacopla la lógica de negocio de la infraestructura tecnológica real. El núcleo solo sabe "qué quiere hacer" (ej. guardar un cliente) mediante la interfaz del puerto, pero no "cómo se hace" (que es responsabilidad de los adaptadores de infraestructura).

### 3.3. Servicios de Aplicación (Application Services)
*   **¿Qué es?**  
    Clases concretas que implementan los casos de uso (puertos de entrada) y coordinan las tareas de negocio.
*   **¿Por qué y para qué se usa?**  
    Clases como `CreateClienteService.java`, `UpdateClienteService.java` o `GetClientesByNombreService.java` en `application/service`. Orquestan el flujo recuperando información a través de los puertos de salida, instanciando objetos del dominio, realizando validaciones transversales, ejecutando las reglas de negocio y disparando eventos.
*   **Impacto en el proyecto:**  
    Actúan como el "director de orquesta". Aseguran que las acciones se realicen en la secuencia correcta, controlando excepciones de negocio y de validación y garantizando que los datos fluyan consistentemente hacia los puertos de salida.

### 3.4. DTO (Data Transfer Object)
*   **¿Qué es?**  
    Objetos planos estructurados diseñados exclusivamente para transportar datos entre capas de manera eficiente sin lógica de negocio asociada.
*   **¿Por qué y para qué se usa?**  
    Utilizados a través de clases en los paquetes `dto` (ej. `CreateClienteDto`, `ClienteResponseDto`). Permiten enviar datos estructurados desde la interfaz del usuario hacia los servicios de aplicación, y viceversa, sin exponer el modelo de datos interno de las entidades de dominio (`ClienteModel`).
*   **Impacto en el proyecto:**  
    Previene la fuga de detalles internos del dominio hacia la capa externa. Permite optimizar la transferencia de datos (por ejemplo, no enviar la contraseña hasheada del cliente en el DTO de respuesta `ClienteResponseDto`), mejorando la seguridad y flexibilidad.

### 3.5. Mappers (Mapeadores)
*   **¿Qué es?**  
    Clases de utilidad encargadas de transformar un objeto de un tipo a otro (ej. de DTO a Entidad de Dominio, o de Entidad de Dominio a Entidad de Base de Datos).
*   **¿Por qué y para qué se usa?**  
    Implementados en los paquetes `mapper` (ej. `ClienteMapper.java`). Se encargan de las transformaciones explícitas de tipos.
*   **Impacto en el proyecto:**  
    Mantiene la pureza de cada capa. Las entidades no contienen código para construirse desde DTOs de interfaz, ni los DTOs conocen cómo persistirse. Los mapeadores centralizan esta conversión, aislando cambios estructurales en una sola clase dedicada.

---

## 4. Componentes de Infraestructura (Infrastructure Layer)

### 4.1. Entrypoint (Punto de Entrada)
*   **¿Qué es?**  
    El componente que inicia la ejecución del sistema o expone su interfaz para que un actor externo interactúe con él.
*   **¿Por qué y para qué se usa?**  
    El entrypoint principal de la aplicación CLI es `ClienteManagementCli.java` (y `UserManagementCli.java` para usuarios).
*   **Impacto en el proyecto:**  
    Representa el canal interactivo con el usuario humano. Traduce las entradas de consola en invocaciones estructuradas a los controladores de la aplicación.

### 4.2. Controladores (Controllers)
*   **¿Qué es?**  
    Clases que agrupan las interfaces de los casos de uso para presentarlas como un único punto de servicio consolidado hacia la capa de interfaz.
*   **¿Por qué y para qué se usa?**  
    `ClienteController.java` recibe todas las dependencias de los casos de uso (`CreateClienteUseCase`, `UpdateClienteUseCase`, etc.) y las expone de manera integrada a la CLI.
*   **Impacto en el proyecto:**  
    Reduce el acoplamiento directo entre la interfaz de usuario (CLI) y la multitud de clases de casos de uso individuales. Si la interfaz cambia, solo interactúa con un único controlador consolidado, simplificando la inyección de dependencias en el Entrypoint.

### 4.3. Manejadores de Comandos / Flujos de Menú (Handlers)
*   **¿Qué es?**  
    Clases que se encargan de ejecutar una acción específica seleccionada en un menú, aislando la lógica de interacción de consola de cada opción individual.
*   **¿Por qué y para qué se usa?**  
    Clases como `CreateClienteHandler.java`, `FindClienteByNombreHandler.java` o `DeleteClienteHandler.java`. Se usan para leer datos específicos de la consola, validarlos en una primera instancia de entrada y llamar a los controladores correspondientes.
*   **Impacto en el proyecto:**  
    Cumple con el **Principio de Responsabilidad Única (SRP)**. En lugar de tener un archivo gigante con un `switch-case` de miles de líneas que controle toda la lógica de lectura e impresión de cada opción, cada comando tiene su propia clase y ciclo de vida autocontenido, facilitando el mantenimiento y agregación de nuevas opciones.

### 4.4. MenuOption (Opciones de Menú)
*   **¿Qué es?**  
    Un enumerado estructurado de Java que define las opciones disponibles para el usuario en la interfaz interactiva.
*   **¿Por qué y para qué se usa?**  
    Definido en `MenuOption.java`. Representa las opciones de la CLI asociándoles un código numérico y una descripción de texto legible (ej. `OPTION_8(8, "Buscar clientes por nombre")`).
*   **Impacto en el proyecto:**  
    Estandariza y hace dinámico el menú interactivo, permitiendo validar las opciones ingresadas por el usuario de forma elegante y centralizada.

### 4.5. ConsoleIO / Scanner (Gestor de Consola)
*   **¿Qué es?**  
    Una clase de infraestructura de utilidad que abstrae las operaciones básicas de lectura y escritura en la consola del sistema utilizando `java.util.Scanner` y `System.out`.
*   **¿Por qué y para qué se usa?**  
    Clase `ConsoleIO.java`. Lee cadenas, enteros y maneja el formateo de salidas y saltos de línea de manera limpia.
*   **Impacto en el proyecto:**  
    Simplifica el código de lectura al evitar la repetición constante del uso del Scanner en los Handlers, controlando errores de entrada de manera estandarizada y permitiendo un código más legible.

### 4.6. DependencyContainer (Inyección de Dependencias Manual)
*   **¿Qué es?**  
    Un componente contenedor encargado de instanciar todas las clases de la aplicación, inyectar sus dependencias requeridas en el constructor y exponer el controlador principal listo para ser usado.
*   **¿Por qué y para qué se usa?**  
    Clase `DependencyContainer.java`. Dado que el proyecto no utiliza frameworks invasivos como Spring Framework, esta clase lee las configuraciones, establece la conexión JDBC a PostgreSQL, inicializa los adaptadores de persistencia y de envío de correo, y construye paso a paso los servicios e inyecta las instancias requeridas.
*   **Impacto en el proyecto:**  
    Mantiene la arquitectura limpia y libre de "magia" o anotaciones propietarias de frameworks de inyección de dependencias. Hace que la aplicación arranque en milisegundos, tenga cero sobrecarga en memoria y sea sumamente explícita al rastrear qué objeto se inyecta en cada clase.

---

## 5. Persistencia y Base de Datos (PostgreSQL & JDBC)

### 5.1. PostgreSQL (Motor de Base de Datos Relacional)
*   **¿Qué es?**  
    Es un sistema de gestión de bases de datos relacionales de código abierto, potente y altamente extensible.
*   **¿Por qué y para qué se usa?**  
    Se usa como el motor de almacenamiento persistente definitivo para todos los datos del negocio (clientes y usuarios).
*   **Impacto en el proyecto:**  
    Garantiza la persistencia e integridad de los datos bajo propiedades ACID (Atomicidad, Consistencia, Aislamiento y Durabilidad), asegurando que la información de los clientes no se pierda al apagar el sistema.

### 5.2. JDBC (Java Database Connectivity)
*   **¿Qué es?**  
    Es una API estándar de Java que permite a las aplicaciones conectarse e interactuar con bases de datos relacionales mediante sentencias SQL estándar.
*   **¿Por qué y para qué se usa?**  
    Se utiliza en los repositorios adaptadores (`ClienteRepositoryPostgreSQL.java`) para enviar consultas SQL (`SELECT`, `INSERT`, `UPDATE`, `DELETE`) de forma nativa a la base de datos sin utilizar un ORM pesado como Hibernate/JPA.
*   **Impacto en el proyecto:**  
    Ofrece el máximo rendimiento posible y un control total sobre las consultas SQL que se ejecutan en el motor de base de datos PostgreSQL, evitando problemas típicos de ORMs como consultas lentas no deseadas (Lazy Loading issues, N+1 query problem).

### 5.3. DatabaseConnectionFactory / DatabaseConfig
*   **¿Qué es?**  
    Clases de utilidad de infraestructura encargadas de estructurar los parámetros de conexión y de fabricar la conexión física de JDBC utilizando la URL de conexión nativa del driver de PostgreSQL (`jdbc:postgresql://host:port/database`).
*   **¿Por qué y para qué se usa?**  
    Están definidas en `com.jcaa.shared.infrastructure.persistence`. Facilitan la obtención de un objeto `java.sql.Connection` listo para operar.
*   **Impacto en el proyecto:**  
    Centraliza la gestión del ciclo de vida de la conexión física a la base de datos, separando los detalles técnicos del puerto adaptador de la persistencia de datos.

### 5.4. Repositorio Adaptador (`ClienteRepositoryPostgreSQL`)
*   **¿Qué es?**  
    Es un adaptador de salida que implementa las interfaces de puerto definidas en la capa de aplicación (`SaveClientePort`, `GetClienteByIdPort`, `GetAllClientePort`, `DeleteClientePort`, `UpdateClientePort`, `GetClientesByNombrePort`, etc.).
*   **¿Por qué y para qué se usa?**  
    Interactúa directamente con la base de datos PostgreSQL a través del objeto `Connection` de JDBC, ejecutando sentencias SQL para mapear los resultados a DTOs de persistencia y luego a entidades del dominio.
*   **Impacto en el proyecto:**  
    Encapsula toda la complejidad del almacenamiento y recuperación física de datos. El resto del sistema no sabe que los datos están en PostgreSQL ni que se utiliza JDBC. Si en el futuro se migra a otra base de datos, solo se debe construir un nuevo adaptador de repositorio que implemente los mismos puertos de salida.

### 5.5. `schema.sql` (Script de Estructura de BD)
*   **¿Qué es?**  
    Un archivo SQL plano que define las tablas, restricciones, índices y tipos de enumerados que estructuran la base de datos.
*   **¿Por qué y para qué se usa?**  
    Ubicado en `src/main/resources/schema.sql`. Define las tablas `users` y `clientes`, y sus relaciones de base de datos.
*   **Impacto en el proyecto:**  
    Permite inicializar y versionar el esquema físico de la base de datos de manera uniforme. Al arrancar el entorno en Docker, este script es ejecutado automáticamente por el contenedor de Postgres, asegurando que la base de datos siempre esté lista y estructurada correctamente para la aplicación.

### 5.6. Enumerados de Base de Datos (ENUMs de Postgres)
*   **¿Qué es?**  
    Tipos de datos especiales en la base de datos relacional que restringen los valores válidos en una columna a un conjunto predefinido de cadenas de texto (ej. `user_role` con valores `'ADMIN', 'MEMBER', 'REVIEWER'`).
*   **¿Por qué y para qué se usa?**  
    Se utilizan en PostgreSQL (`user_role`, `user_status`, `cliente_role`, `cliente_status`) para validar a nivel físico de base de datos que los estados y roles de clientes y usuarios coincidan estrictamente con las reglas del dominio de Java.
*   **Impacto en el proyecto:**  
    Proporciona integridad referencial y de tipos a nivel de base de datos, evitando que datos corruptos o valores extraños entren a las tablas a través de accesos manuales o scripts externos.

---

## 6. Infraestructura de Comunicaciones (SMTP & Email)

### 6.1. SMTP (Simple Mail Transfer Protocol)
*   **¿Qué es?**  
    El protocolo de red estándar utilizado para enviar correos electrónicos en Internet.
*   **¿Por qué y para qué se usa?**  
    Se utiliza como el canal de salida para enviar correos electrónicos automatizados a los clientes cuando se registran o cuando su información cambia.
*   **Impacto en el proyecto:**  
    Permite una comunicación directa del sistema con el cliente final para propósitos de notificación y seguridad.

### 6.2. JavaMail (`javax.mail`) / SmtpConfig
*   **¿Qué es?**  
    La API oficial de Java para componer, enviar y recibir correos electrónicos utilizando protocolos como SMTP, IMAP o POP3. `SmtpConfig` es la clase de configuración asociada.
*   **¿Por qué y para qué se usa?**  
    Se utiliza para configurar las credenciales, el host de correo (en este caso el servidor SMTP de Gmail en el puerto 587), habilitar la seguridad TLS y autenticar las credenciales del sistema para despachar los correos.
*   **Impacto en el proyecto:**  
    Proporciona un mecanismo robusto y estándar para el envío físico de correos electrónicos a nivel de infraestructura, aislando la complejidad del protocolo SMTP.

### 6.3. Adaptador de Email (`JavaMailEmailSenderAdapter`)
*   **¿Qué es?**  
    Clase de infraestructura que actúa como adaptador de salida, implementando la interfaz del puerto `EmailSenderPort`.
*   **¿Por qué y para qué se usa?**  
    Toma los datos del mensaje (destinatario, asunto, cuerpo HTML) y utiliza la API de JavaMail para conectarse, autenticarse y enviar el correo.
*   **Impacto en el proyecto:**  
    Encapsula toda la complejidad técnica del manejo de correos. Si en el futuro el sistema cambia de enviar correos a través de un SMTP tradicional a usar un servicio basado en API HTTP (como Amazon SES, SendGrid o Mailgun), solo se necesitará implementar un nuevo adaptador de email que cumpla con el `EmailSenderPort`, sin alterar el flujo de la aplicación.

---

## 7. Construcción y Dependencias (Maven & Libraries)

### 7.1. Maven & `pom.xml`
*   **¿Qué es?**  
    Maven es una herramienta estándar de gestión y comprensión de proyectos de software en Java. El archivo `pom.xml` (Project Object Model) es el núcleo de su configuración.
*   **¿Por qué y para qué se usa?**  
    Se utiliza para gestionar las dependencias del proyecto, definir la versión de compilación de Java (Java 17) y configurar el ciclo de vida de compilación, testeo y empaquetamiento de la aplicación.
*   **Impacto en el proyecto:**  
    Estandariza el proyecto, permitiendo a cualquier desarrollador clonar el código y compilarlo inmediatamente sin preocuparse por descargar archivos `.jar` manualmente.

### 7.2. Maven Shade Plugin
*   **¿Qué es?**  
    Es un plugin de Maven que permite empaquetar el proyecto Java compilado junto con todas sus dependencias externas de librerías dentro de un único archivo `.jar` ejecutable (conocido como *fat JAR* o *uber-JAR*).
*   **¿Por qué y para qué se usa?**  
    Se configura en el `pom.xml` para empaquetar todo el sistema de gestión de usuarios en el archivo ejecutable final (`users-management-*.jar`) definiendo la clase principal (`Main`) que arrancará por defecto.
*   **Impacto en el proyecto:**  
    Facilita enormemente la distribución y despliegue del sistema. En lugar de tener que copiar decenas de dependencias `.jar` al entorno de ejecución, solo se requiere mover un único archivo `.jar` final y ejecutar `java -jar app.jar`.

### 7.3. Project Lombok
*   **¿Qué es?**  
    Una librería de Java que se conecta al compilador para generar automáticamente código repetitivo (*boilerplate*) como getters, setters, constructores con argumentos, constructores builder y métodos equals/hashcode/toString mediante el uso de anotaciones.
*   **¿Por qué y para qué se usa?**  
    Anotaciones como `@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor` y `@AllArgsConstructor` se utilizan en las entidades de dominio y DTOs para mantener el código limpio y legible.
*   **Impacto en el proyecto:**  
    Reduce drásticamente el tamaño físico de los archivos de código fuente de Java, eliminando miles de líneas de getters y setters repetitivos y disminuyendo la probabilidad de errores humanos al escribir o refactorizar dichos métodos.

### 7.4. BCrypt Criptografía (`at.favre.lib:bcrypt`)
*   **¿Qué es?**  
    Un algoritmo de hashing de contraseñas adaptativo y seguro diseñado específicamente para proteger contraseñas contra ataques de fuerza bruta y tablas de búsqueda precalculadas (*rainbow tables*).
*   **¿Por qué y para qué se usa?**  
    Se utiliza al crear y actualizar clientes y usuarios para cifrar (hashear) sus contraseñas antes de almacenarlas en PostgreSQL.
*   **Impacto en el proyecto:**  
    Garantiza la seguridad criptográfica de las credenciales de los usuarios. Incluso si la base de datos se ve comprometida y los datos son robados, las contraseñas originales no podrán ser descifradas fácilmente, cumpliendo con los estándares modernos de seguridad y protección de datos.

### 7.5. Jakarta Validation API & Hibernate Validator
*   **¿Qué es?**  
    `Jakarta Validation` es la especificación estándar de Java para la validación declarativa de datos a través de anotaciones. `Hibernate Validator` es la implementación concreta de referencia de este estándar.
*   **¿Por qué y para qué se usa?**  
    Se utilizan anotaciones como `@NotBlank`, `@Email`, `@Size` y `@Pattern` en las clases de datos. Un validador central (`ValidatorProvider.java`) ejecuta la validación de estos datos antes de procesarlos en el dominio.
*   **Impacto en el proyecto:**  
    Garantiza que la validación sea declarativa, centralizada y estándar en todo el sistema. Evita tener múltiples validaciones de tipo `if (x == null || x.isEmpty())` repartidas caóticamente por todo el código, mejorando la mantenibilidad.

### 7.6. SLF4J (Simple Logging Facade for Java) & slf4j-simple
*   **¿Qué es?**  
    SLF4J es una interfaz o fachada que abstrae diferentes frameworks de registro de logs (como Logback o Log4J). `slf4j-simple` es una implementación ligera que imprime los logs directamente en la consola del sistema.
*   **¿Por qué y para qué se usa?**  
    Se utiliza a través de instancias de `Logger` (ej. `private static final Logger log = LoggerFactory.getLogger(Main.class)`) para registrar eventos informativos, advertencias y errores del sistema de forma estandarizada.
*   **Impacto en el proyecto:**  
    Permite un registro de actividades limpio y estructurado. Facilita la depuración de problemas en entornos de producción y permite cambiar el motor de logs subyacente sin tener que modificar una sola línea de código en las clases de negocio.

---

## 8. Contenerización y Despliegue (Docker & Docker Compose)

### 8.1. Contenedores de Docker (Docker Containers)
*   **¿Qué es?**  
    Unidades estandarizadas de desarrollo y ejecución de software que empaquetan el código de una aplicación junto con sus dependencias de sistema operativo, librerías y configuraciones en una imagen aislada y ejecutable.
*   **¿Por qué y para qué se usa?**  
    Se utilizan para empaquetar y ejecutar la aplicación Java y la base de datos PostgreSQL de manera idéntica en cualquier máquina o servidor.
*   **Impacto en el proyecto:**  
    Resuelve el problema de "en mi máquina funciona". No requiere que el desarrollador instale localmente PostgreSQL o Java de una versión específica. Con Docker instalado, todo arranca idénticamente en cualquier sistema operativo.

### 8.2. Dockerfile
*   **¿Qué es?**  
    Un archivo de texto de configuración con instrucciones secuenciales para construir una imagen Docker personalizada de la aplicación.
*   **¿Por qué y para qué se usa?**  
    Usa un proceso de **construcción multietapa (multistage build)**:
    1.  *Etapa de construcción:* Descarga Maven y la JDK 17, copia el código fuente, y compila y empaqueta el JAR (`mvn package`).
    2.  *Etapa de ejecución:* Copia únicamente el archivo JAR resultante en una imagen limpia con la JRE 17 de Java, descartando todo el entorno pesado de compilación y el código fuente.
*   **Impacto en el proyecto:**  
    Optimiza drásticamente el tamaño de la imagen final del contenedor (reduciendo el consumo de disco y red) y mejora la seguridad al no incluir el código fuente ni las herramientas de compilación en el contenedor que se ejecutará en producción.

### 8.3. Docker Compose (`docker-compose.yml`)
*   **¿Qué es?**  
    Una herramienta para definir y ejecutar aplicaciones Docker compuestas por múltiples contenedores mediante un único archivo de configuración estructurado en formato YAML.
*   **¿Por qué y para qué se usa?**  
    Define y orquestar dos servicios esenciales:
    1.  `db`: El contenedor que ejecuta PostgreSQL 15 alpine.
    2.  `app`: El contenedor que ejecuta la aplicación Java interactiva CLI construida a partir del Dockerfile.
*   **Impacto en el proyecto:**  
    Simplifica el arranque y apagado del sistema de manera unificada. Ejecutando un solo comando (`docker compose up`), Docker se encarga de crear la red de comunicación, configurar las variables de entorno, mapear los puertos y montar los volúmenes en el orden adecuado de dependencias.

### 8.4. Puertos de Red de Docker (Network Ports Mapping)
*   **¿Qué es?**  
    La capacidad de Docker de mapear un puerto de red físico de la máquina anfitrión (*host*) hacia un puerto interno específico de un contenedor en ejecución (definido en la directiva `ports`).
*   **¿Por qué y para qué se usa?**  
    En el servicio de base de datos `db`, se mapea `"5432:5432"`. Esto significa que el puerto interno 5432 de PostgreSQL se expone en el puerto 5432 de la máquina anfitrión.
*   **Impacto en el proyecto:**  
    Permite que la máquina física tenga acceso a la base de datos PostgreSQL dentro del contenedor. De esta forma, el desarrollador puede conectar herramientas externas (como DBeaver, pgAdmin, IntelliJ Database Client) directamente a `localhost:5432` para auditar, consultar y administrar los datos almacenados de forma visual.

### 8.5. Redes de Docker (Docker Networks)
*   **¿Qué es?**  
    Un canal virtual de red aislado creado automáticamente por Docker Compose que permite la intercomunicación segura entre contenedores que pertenecen a los mismos servicios definidos.
*   **¿Por qué y para qué se usa?**  
    Permite al contenedor `app` encontrar y conectarse al contenedor `db` utilizando simplemente su nombre de servicio de red (`db`) a través del DNS interno de Docker (ej. `DB_HOST=db`).
*   **Impacto en el proyecto:**  
    Aísla la base de datos de la red externa general para mayor seguridad y elimina la necesidad de configurar direcciones IP estáticas o dinámicas que cambian en cada arranque del contenedor, haciendo que la conexión sea predecible y robusta.

### 8.6. Volúmenes de Docker (Docker Volumes Mapping)
*   **¿Qué es?**  
    Mapeos que enlazan una ruta o archivo físico de la máquina anfitrión con una ruta interna dentro del sistema de archivos de un contenedor Docker en ejecución.
*   **¿Por qué y para qué se usa?**  
    En el servicio `db`, se mapea `./src/main/resources/schema.sql:/docker-entrypoint-initdb.d/init.sql`.
*   **Impacto en el proyecto:**  
    Al montar el script de creación SQL dentro de la carpeta especial de inicialización de PostgreSQL (`/docker-entrypoint-initdb.d/`), la base de datos ejecuta automáticamente el script en su primer arranque. Esto automatiza la creación del esquema y tablas del sistema de forma transparente.

### 8.7. Variables de Entorno (Environment Variables)
*   **¿Qué es?**  
    Valores dinámicos clave-valor almacenados a nivel de sistema operativo y accesibles para las aplicaciones en tiempo de ejecución.
*   **¿Por qué y para qué se usa?**  
    Compose inyecta valores como `DB_HOST=db`, `DB_PORT=5432`, `DB_NAME`, `DB_USERNAME` y `DB_PASSWORD` en el contenedor de la aplicación.
*   **Impacto en el proyecto:**  
    Desacopla la configuración del código ejecutable. Permite cambiar el destino de la base de datos o las credenciales simplemente modificando el archivo `docker-compose.yml` o inyectando variables del sistema, cumpliendo con las mejores prácticas de la metodología *Twelve-Factor App* de desarrollo nativo en la nube.

### 8.8. Configuración Dinámica (`application.properties`)
*   **¿Qué es?**  
    Un archivo de propiedades estructurado en formato texto plano que almacena configuraciones estáticas y valores por defecto del sistema.
*   **¿Por qué y para qué se usa?**  
    Ubicado en `src/main/resources/application.properties` y cargado por la clase `AppProperties.java`. Almacena las variables de base de datos por defecto para ejecuciones locales sin Docker, y los parámetros de conexión SMTP para el envío de correos electrónicos.
*   **Impacto en el proyecto:**  
    Evita colocar datos en código duro (*hardcoding*) dentro de las clases de Java, permitiendo modificar parámetros del sistema de forma externa y rápida sin tener que volver a compilar toda la aplicación.

### 8.9. pgAdmin (Plataforma Web de Administración de Bases de Datos)
*   **¿Qué es?**  
    Una herramienta gráfica web de código abierto muy popular para la administración, consulta y desarrollo de bases de datos PostgreSQL.
*   **¿Por qué y para qué se usa?**  
    Se despliega como un contenedor Docker independiente (`users-pgadmin`) en la misma red que la base de datos PostgreSQL (`users-db`). Se monta un archivo de configuración local `./pgadmin-servers.json` en la ruta `/pgadmin4/servers.json` dentro del contenedor para pre-registrar automáticamente la conexión al servidor de base de datos. De este modo, los desarrolladores pueden ver y consultar las tablas (`users`, `clientes`) directamente sin tener que ingresar la dirección de host, el puerto o el nombre de base de datos manualmente.
*   **Impacto en el proyecto:**  
    Mejora sustancialmente la comodidad de depuración y administración visual de los datos persistentes. Al estar preconfigurado y contenerizado, se inicia instantáneamente listo para usarse junto con el resto de la aplicación, eliminando la necesidad de realizar configuraciones manuales de red y manteniendo el entorno limpio y portable.


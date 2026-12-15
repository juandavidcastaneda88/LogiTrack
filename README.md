# LogiTrack S.A. — Backend REST API

API REST para la gestión de bodegas, productos, inventarios, movimientos, usuarios, auditoría y reportes de LogiTrack S.A.

> **Alcance de este repositorio:** contiene el backend desarrollado con Spring Boot y los archivos de configuración y base de datos publicados para esta entrega. El frontend se conserva por separado y no forma parte de este repositorio.

## 1. Descripción general

LogiTrack permite administrar inventario distribuido en varias bodegas. El backend expone endpoints HTTP que reciben solicitudes, validan los datos, aplican las reglas de negocio y consultan o actualizan MySQL.

Sus funcionalidades principales son:

- Autenticación de usuarios mediante JWT.
- Administración de usuarios y roles `ADMIN` y `EMPLEADO`.
- Creación, consulta, actualización y eliminación de bodegas y productos, según los permisos asignados.
- Registro de entradas, salidas y transferencias de inventario.
- Consulta de existencias por producto y por bodega.
- Registro de auditoría de operaciones relevantes.
- Generación de reportes consolidados de inventario.
- Documentación interactiva de la API mediante Swagger / OpenAPI.

## 2. Tecnologías

| Tecnología | Uso en el proyecto |
|---|---|
| Java 21 | Lenguaje y plataforma de ejecución. |
| Spring Boot 4.2.0 | Arranque y configuración de la aplicación backend. |
| Spring Web | Exposición de endpoints REST. |
| Spring Data JPA | Acceso y persistencia de entidades. |
| Hibernate | Implementación ORM utilizada por JPA. |
| Spring Security | Autenticación y autorización de solicitudes. |
| JWT | Identificación del usuario en solicitudes protegidas. |
| BCrypt | Protección de contraseñas almacenadas. |
| MySQL 8 | Base de datos relacional. |
| Swagger / OpenAPI 3 | Documentación y pruebas manuales de endpoints. |
| Maven Wrapper | Compilación, pruebas y ejecución del proyecto. |

## 3. Estructura del backend

El código Java se encuentra en `backend/src/main/java/com/logitrack/`.

```text
backend/
├── src/
│   ├── main/
│   │   ├── java/com/logitrack/
│   │   │   ├── config/       # Configuración general, seguridad, OpenAPI y datos iniciales
│   │   │   ├── controller/   # Controladores y endpoints REST
│   │   │   ├── dto/          # Objetos para recibir y devolver datos
│   │   │   ├── exception/    # Manejo centralizado de excepciones
│   │   │   ├── model/        # Entidades y tipos del dominio
│   │   │   ├── repository/   # Acceso a datos mediante Spring Data JPA
│   │   │   ├── security/     # Componentes de autenticación y JWT
│   │   │   ├── service/      # Reglas de negocio y coordinación de operaciones
│   │   │   └── util/         # Utilidades, incluidas capturas para auditoría
│   │   └── resources/
│   │       └── application.properties
│   └── test/                 # Pruebas automatizadas
├── pom.xml                   # Dependencias y configuración Maven
├── mvnw / mvnw.cmd           # Maven Wrapper
└── Dockerfile                # Imagen de la API
```

### Responsabilidad de cada capa

| Paquete | Responsabilidad | Ejemplo en LogiTrack |
|---|---|---|
| `controller` | Recibe las solicitudes HTTP, obtiene parámetros o DTO y devuelve respuestas. | `BodegaController`, `MovimientoController`, `ReporteController`. |
| `service` | Aplica reglas de negocio, validaciones y coordinación de operaciones. | `MovimientoService`, `ProductoService`, `ReporteService`, `AuditoriaService`. |
| `repository` | Consulta y persiste entidades en la base de datos mediante JPA. | Repositorios de inventarios y movimientos. |
| `model` | Representa las entidades y conceptos del dominio. | `Usuario`, `Bodega`, `Producto`, `Movimiento`. |
| `dto` | Define la estructura de los datos que entran y salen de la API. | Solicitudes de creación y respuestas de reportes. |
| `config` | Configura componentes generales de Spring. | `SecurityConfig`, configuración OpenAPI e inicialización. |
| `security` | Valida credenciales y tokens, y establece el contexto de autenticación. | `JwtService`, `JwtAuthenticationFilter`. |
| `exception` | Convierte excepciones en respuestas de error controladas. | `GlobalExceptionHandler`. |
| `util` | Agrupa funciones auxiliares reutilizables. | Conversión o captura de valores para auditoría. |

## 4. Cómo viaja una solicitud por el backend

El navegador o cliente API no se conecta directamente a MySQL. La comunicación sigue esta secuencia:

1. El cliente envía una solicitud HTTP y, si la ruta está protegida, incluye `Authorization: Bearer <token>`.
2. Spring Security procesa la solicitud y valida el JWT cuando corresponde.
3. El `Controller` recibe los datos y delega la operación al `Service`.
4. El `Service` aplica las reglas de negocio y coordina las operaciones necesarias.
5. Los `Repository` utilizan Spring Data JPA / Hibernate para consultar o persistir entidades.
6. MySQL devuelve o almacena la información.
7. El backend responde con un código HTTP y, habitualmente, un cuerpo JSON.

Esta separación permite mantener diferenciadas la entrada HTTP, la lógica del negocio y el acceso a datos.

## 5. Modelo de datos

La base de datos utiliza siete tablas principales:

| Tabla | Propósito |
|---|---|
| `usuarios` | Datos de las cuentas, correo, contraseña protegida, rol y estado. |
| `bodegas` | Información de las sedes o centros de almacenamiento. |
| `productos` | Catálogo de productos, categoría, precio y stock global. |
| `inventarios` | Cantidad de cada producto almacenada en cada bodega. |
| `movimientos` | Cabecera de cada entrada, salida o transferencia. |
| `movimiento_detalles` | Productos y cantidades que componen cada movimiento. |
| `auditorias` | Tipo de operación, fecha, actor, entidad afectada y valores anteriores/nuevos. |

### Relación entre productos, bodegas e inventarios

Un mismo producto puede estar repartido entre varias bodegas. La tabla `inventarios` representa la relación entre `bodegas` y `productos` y conserva la cantidad de cada combinación. Existe una restricción única para la pareja bodega-producto, con el fin de evitar dos registros de inventario para la misma combinación.

`productos.stock` representa el total global. Los servicios de movimientos mantienen ese total coordinado con las existencias distribuidas en `inventarios`.

## 6. Reglas de los movimientos de inventario

Los movimientos se procesan en la capa de servicios y se ejecutan dentro de una transacción.

| Tipo | Bodega origen | Bodega destino | Efecto en el stock global |
|---|---|---|---|
| `ENTRADA` | No aplica | Obligatoria | Aumenta. |
| `SALIDA` | Obligatoria | No aplica | Disminuye después de verificar existencias suficientes. |
| `TRANSFERENCIA` | Obligatoria | Obligatoria y diferente de la origen | No cambia; redistribuye unidades entre bodegas. |

Reglas adicionales:

- La cantidad de cada detalle debe ser positiva.
- Cada detalle identifica un producto.
- No se admiten líneas repetidas del mismo producto en una única solicitud.
- Una salida no puede dejar existencias negativas.
- Si una validación falla durante la operación, la transacción se revierte para evitar un movimiento parcial.
- Los movimientos se conservan como historial; no se exponen operaciones de actualización o eliminación para alterar asientos históricos.
- Los ajustes de stock se registran mediante entradas o salidas, no editando directamente el stock del producto.

## 7. Seguridad: registro, login y JWT

### Registro de usuario

`POST /api/auth/register` recibe los datos de registro. El backend valida que el correo no esté duplicado, protege la contraseña con BCrypt y asigna el rol `EMPLEADO` y estado `PENDIENTE`. El rol administrativo no debe poder asignarse enviando un valor desde el cliente.

Un administrador puede consultar usuarios y aprobar o rechazar solicitudes. Solo una cuenta activa puede iniciar sesión y obtener un JWT.

### Inicio de sesión

`POST /api/auth/login` recibe correo y contraseña. Si las credenciales son válidas, el backend devuelve un token JWT y los datos básicos del usuario.

En las solicitudes protegidas, el cliente envía el encabezado:

```http
Authorization: Bearer <token>
```

`JwtAuthenticationFilter` procesa el token y `JwtService` participa en su generación y validación. Spring Security aplica las reglas de acceso según el rol.

### Roles

- `ADMIN`: puede realizar las operaciones administrativas habilitadas, como gestionar bodegas y productos y administrar usuarios.
- `EMPLEADO`: puede consultar información y registrar movimientos de inventario de acuerdo con las reglas del sistema.

La autorización efectiva se aplica en el backend; ocultar una opción en una interfaz no sustituye la protección de los endpoints.

### Auditoría

`AuditoriaService` registra operaciones relevantes desde la capa de servicios. Los registros pueden incluir:

- Tipo de operación: `INSERT`, `UPDATE` o `DELETE`.
- Fecha y hora.
- Usuario responsable, cuando está disponible.
- Entidad e identificador afectados.
- Valores anteriores y valores nuevos, almacenados como snapshots JSON.

La auditoría permite revisar quién realizó una operación y qué cambió. El propio registro de auditoría no genera otra auditoría, para evitar recursión.

## 8. Endpoints principales

Las rutas se documentan también desde Swagger. Las operaciones protegidas requieren un JWT válido y, cuando corresponde, el rol adecuado.

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/auth/register` | Registrar una solicitud de cuenta de empleado. |
| `POST` | `/api/auth/login` | Validar credenciales y obtener JWT. |

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/productos` | Consultar productos. |
| `GET` | `/api/productos/{id}` | Consultar un producto por ID. |
| `POST` | `/api/productos` | Crear un producto. |
| `PUT` | `/api/productos/{id}` | Actualizar un producto. |
| `DELETE` | `/api/productos/{id}` | Eliminar un producto, sujeto a las reglas y permisos. |
| `GET` | `/api/productos/stock-bajo` | Consultar productos con stock inferior al umbral definido por el backend. |

### Bodegas

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/bodegas` | Consultar bodegas. |
| `GET` | `/api/bodegas/{id}` | Consultar una bodega por ID. |
| `POST` | `/api/bodegas` | Crear una bodega. |
| `PUT` | `/api/bodegas/{id}` | Actualizar una bodega. |
| `DELETE` | `/api/bodegas/{id}` | Eliminar una bodega, sujeto a las reglas y permisos. |

### Movimientos

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/movimientos` | Consultar movimientos; admite filtros opcionales `desde` y `hasta`. |
| `GET` | `/api/movimientos/{id}` | Consultar un movimiento por ID. |
| `POST` | `/api/movimientos` | Registrar una entrada, salida o transferencia. |

### Usuarios, estado, reportes y auditoría

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/usuarios` | Consultar usuarios. |
| `PATCH` | `/api/usuarios/{id}/rol` | Cambiar el rol de un usuario según permisos. |
| `PATCH` | `/api/usuarios/{id}/estado` | Aprobar, activar o rechazar una cuenta según las reglas del sistema. |
| `GET` | `/api/status` | Consultar el endpoint de estado del servicio. |
| `GET` | `/api/reportes/resumen` | Obtener indicadores consolidados de inventario. |
| `GET` | `/api/auditorias` | Consultar registros de auditoría. |

## 9. Reportes

`GET /api/reportes/resumen` agrupa información de los repositorios y devuelve indicadores como:

- Total de bodegas.
- Total de productos.
- Stock global.
- Movimientos registrados durante el día.
- Total de movimientos registrados.
- Stock agregado por bodega.
- Productos con mayor cantidad de unidades involucradas en movimientos.
- Productos con stock global inferior a 10 unidades.

El ranking de productos más movidos considera las unidades de los detalles de los movimientos; no representa exclusivamente ventas ni salidas.

## 10. Configuración mediante variables de entorno

La configuración sensible se suministra mediante variables de entorno. No guardes contraseñas reales ni secretos JWT en `application.properties`, `.env.example`, capturas o commits.

| Variable | Propósito |
|---|---|
| `SERVER_PORT` | Puerto HTTP de Spring Boot; por defecto es `8080`. |
| `DB_URL` | URL JDBC de la base de datos. |
| `DB_USERNAME` | Usuario de MySQL. |
| `DB_PASSWORD` | Contraseña de MySQL. |
| `JWT_SECRET` | Secreto utilizado para firmar y validar tokens JWT. Debe ser aleatorio y suficientemente largo (32 bytes o más). |
| `JWT_EXPIRATION_MS` | Duración del token en milisegundos. |
| `ADMIN_NAME` | Nombre de la cuenta administradora inicial. |
| `ADMIN_LASTNAME` | Apellido de la cuenta administradora inicial. |
| `ADMIN_EMAIL` | Correo de la cuenta administradora inicial. |
| `ADMIN_PASSWORD` | Contraseña inicial del administrador si la cuenta aún no existe. No implica cambiar la contraseña de una cuenta ya creada. |
| `DDL_AUTO` | Estrategia de actualización del esquema JPA; en desarrollo se utiliza `update` como valor predeterminado. |
| `SEED_DEMO_DATA` | Controla la inicialización de datos de demostración cuando está habilitada. |
| `CORS_ALLOWED_ORIGINS` | Orígenes web permitidos para solicitudes desde el navegador. |
| `SHOW_SQL` | Controla la visualización de SQL en los registros, si está habilitada. |

### Base de datos utilizada por el backend de GitHub

En el entorno local preparado para este repositorio, el backend publicado se conecta a `logitrack_db_github`. Configura `DB_URL` explícitamente para que no utilice por error la base `logitrack_db` del proyecto original.

Ejemplo de URL JDBC para la copia de GitHub:

```text
jdbc:mysql://localhost:3306/logitrack_db_github?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota
```

`DB_USERNAME` y `DB_PASSWORD` deben corresponder a tu instalación local de MySQL. `JWT_SECRET` debe ser un valor aleatorio propio; no reutilices el texto de ejemplo de ningún archivo.

> **Importante sobre `database/data.sql`:** el script incluido contiene `USE logitrack_db;`. Antes de ejecutarlo para este entorno, verifica o ajusta el esquema de destino a `logitrack_db_github`. No lo ejecutes sin revisar esa instrucción, porque podrías insertar datos en la base del proyecto original.

## 11. Requisitos y ejecución local en Windows

### Requisitos

- JDK 21.
- MySQL 8.x en ejecución.
- Windows PowerShell.
- Las variables de entorno configuradas para la conexión de base de datos y seguridad.

### Paso 1. Verificar MySQL y la base

Inicia el servicio MySQL y confirma en MySQL Workbench que existe `logitrack_db_github` y que contiene las tablas del sistema. Esta base es independiente de `logitrack_db`; sus cambios no se sincronizan automáticamente.

### Paso 2. Configurar IntelliJ IDEA

1. Abre la carpeta `backend` de este repositorio como proyecto Maven.
2. Selecciona Java 21 como SDK del proyecto.
3. Abre **Run → Edit Configurations** y selecciona `LogiTrackApplication`.
4. En **Environment variables**, configura al menos `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `ADMIN_PASSWORD`.
5. Para este backend, `SERVER_PORT` debe ser `8080` salvo que tengas un motivo para usar otro puerto.

No compartas los valores de las variables sensibles.

### Paso 3. Compilar y ejecutar las pruebas

Desde PowerShell, en la carpeta `backend`:

```powershell
.\mvnw.cmd clean test
```

### Paso 4. Iniciar la API

Puedes ejecutar `LogiTrackApplication` desde IntelliJ o iniciar Spring Boot mediante Maven:

```powershell
.\mvnw.cmd spring-boot:run
```

Cuando la aplicación inicie correctamente, la API estará disponible en `http://localhost:8080`.

### Paso 5. Abrir Swagger

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Para probar rutas protegidas, ejecuta primero `POST /api/auth/login`, copia el campo `token` en Swagger y utiliza **Authorize**. No publiques el token.

## 12. Archivos de despliegue

El repositorio incluye `backend/Dockerfile` y `docker-compose.yml` para describir una ejecución contenerizada de la API y MySQL. También incluye `.env.example` como plantilla de variables; debe copiarse a `.env` y completarse localmente antes de usar Docker Compose. El archivo `.env` real no debe subirse a GitHub.

La ejecución local verificada para este proyecto se realizó con IntelliJ/Maven y MySQL. La presencia de los archivos Docker no significa por sí sola que el despliegue con Docker haya sido probado en todos los equipos.

## 13. Pruebas y verificación funcional

Durante la preparación local se verificaron:

- Compilación y empaquetado Maven satisfactorios.
- Ejecución de la prueba automatizada del proyecto sin fallos en esa ejecución.
- Arranque de Spring Boot con Java 21.
- Conexión de HikariCP a MySQL 8.
- Inicio de Tomcat en el puerto configurado.
- Autenticación JWT mediante Swagger.
- Consultas GET de bodegas, productos, stock bajo, movimientos, usuarios, reportes y auditorías.
- Creación de un producto de prueba mediante POST y respuesta HTTP `201 Created`.

Las pruebas funcionales anteriores corresponden a la base y al entorno local que se utilizaron durante la verificación. Los resultados pueden variar si se ejecuta el backend con otra base de datos o con otros datos.

## 14. Historial de integración del repositorio

El backend se integró en cinco etapas, reflejadas en el historial Git:

1. `feat: estructura inicial y gestion de inventario`
2. `feat: autenticacion JWT y gestion de usuarios`
3. `feat: movimientos y auditoria de inventario`
4. `feat: reportes y consultas de inventario`
5. `chore: configuracion de despliegue y base de datos`

Cada commit incorpora una parte funcional o de configuración del backend. El historial permite revisar la evolución del proyecto por etapas.

## 15. Consideraciones de seguridad y producción

Antes de utilizar el sistema en un entorno productivo:

- Genera un `JWT_SECRET` aleatorio y guárdalo en un gestor seguro de secretos.
- Define contraseñas robustas para MySQL y para el administrador.
- No publiques archivos `.env`, tokens JWT ni credenciales.
- Configura HTTPS y orígenes CORS específicos.
- Revisa las reglas de autorización para cada endpoint.
- Configura copias de seguridad y una política de conservación de auditoría.
- Considera migraciones de base de datos versionadas y validación del esquema en lugar de depender únicamente de `ddl-auto=update`.

---

**LogiTrack S.A.** · Backend de gestión y auditoría de inventario.

# ms-usuarios

Microservicio Spring Boot para autenticacion JWT y gestion de usuarios, clientes y tipos de usuario.

## Stack

- Java 17
- Spring Boot 3.3.6
- Spring Security + JWT
- Spring Data JPA
- MySQL 8
- Flyway
- Springdoc OpenAPI
- Actuator + Prometheus
- Eureka Client
- Docker / Docker Compose

## Contexto del servicio

- Context path: `/usuarios`
- Puerto aplicacion: `8080`
- Puerto management: `8081`
- Swagger UI: `http://localhost:8080/usuarios/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/usuarios/v3/api-docs`
- Health Actuator: `http://localhost:8081/actuator/health`

## Variables de entorno

Estas variables son necesarias para ejecutar la aplicacion fuera de `docker-compose`:

| Variable | Descripcion |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | Perfil activo. Default: `prod`. |
| `SPRING_DATASOURCE_URL` | URL JDBC de MySQL. |
| `DB_USER` | Usuario de base de datos. |
| `DB_PASS` | Password de base de datos. |
| `JWT_SECRET` | Secreto JWT. Debe tener al menos 32 caracteres. |
| `JWT_EXPIRATION` | Expiracion del token en ms. Default: `86400000`. |
| `EUREKA_URL` | URL de Eureka. Default: `http://dan-eureka:8761/eureka/`. |
| `GRAYLOG_HOST` | Host de Graylog/GELF. Default: `localhost`. |
| `GRAYLOG_PORT` | Puerto GELF. Default: `12201`. |

## Ejecucion local

### Opcion 1: Docker Compose

El repositorio incluye un entorno local con MySQL y la aplicacion:

```bash
docker-compose up --build
```

Notas:

- El compose expone `8080` y `8081`.
- Usa credenciales de desarrollo para MySQL y un `JWT_SECRET` de ejemplo.
- El servicio Eureka esta comentado; si no existe una instancia accesible, el cliente intentara registrarse igualmente.

### Opcion 2: Maven

Requisitos:

- JDK 17
- `JAVA_HOME` configurado
- MySQL accesible

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Estructura principal

```text
src/main/java/dan/ms/tp/msusuarios
|- config
|- dao
|- dto
|- exception
|- modelo
|- rest
|- security
`- service
```

## Endpoints principales

Todos los endpoints cuelgan de `/usuarios`.

### Autenticacion

- `POST /api/auth/login`

Ejemplo:

```json
{
  "userName": "admin",
  "password": "password123"
}
```

### Usuarios

- `GET /api/usuarios`
- `GET /api/usuarios/{id}`
- `POST /api/usuarios`
- `PUT /api/usuarios/{id}`
- `DELETE /api/usuarios/{id}`

Autorizacion:

- `ADMIN`: CRUD completo
- `EMPLEADO`: solo consulta por id

### Clientes

- `GET /api/clientes`
- `GET /api/clientes/{id}`
- `POST /api/clientes`
- `PUT /api/clientes/{id}`
- `DELETE /api/clientes/{id}`

Autorizacion:

- `ADMIN`: CRUD completo
- `EMPLEADO`: lectura

### Tipos de usuario

- `GET /api/tipo-usuario`
- `GET /api/tipo-usuario/{id}`

Autorizacion:

- `ADMIN` y `EMPLEADO`

### Diagnostico

- `GET /api/health`
- `GET|POST|PUT|DELETE /api/echo` solo con perfil `dev`

## Base de datos

El esquema oficial del servicio esta en [src/main/resources/db/migration/V1__init_schema.sql](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/db/migration/V1__init_schema.sql:1) y es gestionado por Flyway.

Tablas principales:

- `USR_TIPO_USUARIO`
- `USR_CLIENTES`
- `USR_USUARIOS`

## Observabilidad y seguridad

- Seguridad stateless con JWT.
- Passwords codificados con BCrypt.
- Actuator expuesto en puerto separado.
- Metricas Prometheus habilitadas.
- Logging GELF configurable por variables de entorno.

## Auditoria tecnica

Hallazgos principales detectados sobre el estado actual del repositorio:

1. El update de usuarios contradice su propio contrato.
   `UsuarioService` intenta tratar la password como opcional en actualizacion (`request.password() != null && !request.password().isBlank()`), pero `UsuarioRequest` exige `@NotBlank` y `@Size(min = 8)`. En la practica, `PUT /api/usuarios/{id}` no permite conservar password sin reenviarla. Referencias: [UsuarioService.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/service/UsuarioService.java:60), [UsuarioRequest.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/dto/request/UsuarioRequest.java:15).

2. Hay validaciones de unicidad incompletas que pueden terminar en error 500.
   En alta de usuario se valida `correoElectronico`, pero en update no. Como la tabla tiene `UK_USUARIO_CORREO`, una colision puede terminar en excepcion de persistencia no mapeada a 400. Referencias: [UsuarioService.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/service/UsuarioService.java:42), [UsuarioService.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/service/UsuarioService.java:75), [V1__init_schema.sql](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/db/migration/V1__init_schema.sql:50).

3. El mismo problema existe en clientes con `correoElectronico`.
   `ClienteService` solo valida unicidad por `CUIT`, pero el esquema tambien exige unicidad en `CORREO_ELECTRONICO`. Un duplicado terminaria en fallo de BD en vez de respuesta de negocio. Referencias: [ClienteService.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/service/ClienteService.java:33), [ClienteService.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/msusuarios/service/ClienteService.java:65), [V1__init_schema.sql](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/db/migration/V1__init_schema.sql:36).

4. Existe deriva entre el esquema oficial y el dump legado.
   `db/migration/V1__init_schema.sql` define `SALDO_CTA_CTE`, `DECIMAL(18,2)` y restricciones mas completas, mientras `src/main/resources/data/dan.sql` usa `double`, omite `SALDO_CTA_CTE` y no refleja todas las unicidades. Esto puede confundir despliegues manuales o bootstrap fuera de Flyway. Referencias: [V1__init_schema.sql](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/db/migration/V1__init_schema.sql:24), [dan.sql](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/data/dan.sql:30).

5. La prueba de contexto no esta aislada para CI/local.
   Existe `@SpringBootTest`, pero la configuracion base exige datasource y `JWT_SECRET` por variables de entorno. No hay perfil de test visible en el repo. Aun con Java instalado, esta prueba depende de configuracion externa si no se provee override. Referencias: [MsUsuariosApplicationTests.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/test/java/dan/ms/tp/msusuarios/MsUsuariosApplicationTests.java:6), [application.properties](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/application.properties:21), [application.properties](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/resources/application.properties:47).

6. Hay un repositorio duplicado y fuera del arbol funcional.
   `src/main/java/dan/ms/tp/com/josh/msusuarios/dao/ClienteJpaRepository.java` no pertenece al paquete principal escaneado por Spring y agrega ruido de mantenimiento. Referencia: [ClienteJpaRepository.java](/abs/path/C:/Users/jonat/Downloads/usuario-microservice-main/usuario-microservice-main/ms-usuarios-master/src/main/java/dan/ms/tp/com/josh/msusuarios/dao/ClienteJpaRepository.java:1).

7. Hay artefactos de codificacion de texto en multiples archivos.
   Se observan caracteres corruptos en comentarios y descripciones, lo que indica mezcla de codificacion del repositorio. No rompe la logica, pero si degrada mantenimiento, diffs y documentacion.

## Verificacion realizada

- Revision estatica de configuracion, seguridad, servicios, DTOs, migraciones y pipeline.
- Intento de ejecutar `.\mvnw.cmd test` en Windows.

Resultado:

- No fue posible ejecutar tests en este entorno porque `JAVA_HOME` no esta configurado.

## Recomendaciones inmediatas

1. Separar DTOs de create y update para usuarios, o hacer opcional la password solo en update.
2. Validar unicidad de `correoElectronico` en `UsuarioService.update` y en `ClienteService` antes de persistir.
3. Retirar o marcar como legado `src/main/resources/data/dan.sql` para que Flyway sea la unica fuente de verdad del schema.
4. Agregar configuracion de test (`application-test.properties` o `@TestPropertySource`) para que `@SpringBootTest` no dependa de secretos externos.
5. Configurar `JAVA_HOME` en CI y local antes de usar `mvnw`.

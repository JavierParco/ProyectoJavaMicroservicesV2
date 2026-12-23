# Proyecto Java Microservices V2

API REST desarrollada con Java y Spring Boot para la gestión bancaria de clientes, cuentas y movimientos. Permite administrar personas y clientes, asociar cuentas bancarias, registrar créditos y débitos, aplicar reglas de negocio y generar reportes por rango de fechas.

## Contenido

- [Descripción general](#descripción-general)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Funcionalidades](#funcionalidades)
- [Modelo de datos](#modelo-de-datos)
- [API REST](#api-rest)
- [Configuración y ejecución](#configuración-y-ejecución)
- [Despliegue con Docker Compose](#despliegue-con-docker-compose)
- [Base de datos](#base-de-datos)
- [Pruebas con Postman](#pruebas-con-postman)
- [Pruebas automatizadas](#pruebas-automatizadas)
- [Validaciones y manejo de errores](#validaciones-y-manejo-de-errores)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Consideraciones de seguridad](#consideraciones-de-seguridad)

## Descripción general

El proyecto implementa un servicio REST para operaciones bancarias básicas:

- CRUD de clientes.
- CRUD de cuentas bancarias.
- Registro y consulta de movimientos.
- Asociación de cuentas con clientes.
- Consulta de movimientos por cuenta.
- Reporte de movimientos por cliente y fechas.
- Control de saldo disponible y cupo diario de débitos.
- Respuestas de error centralizadas con formato estructurado.

El servicio escucha por defecto en el puerto `8082`.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 17 | Lenguaje de programación |
| Spring Boot 3.4.5 | Framework principal |
| Spring Web | Controladores REST |
| Spring Data JPA / Hibernate | Persistencia y acceso a datos |
| PostgreSQL | Motor de base de datos |
| Jakarta Validation | Validación de DTO y entidades |
| Lombok | Generación de constructores, getters y builders |
| Maven | Gestión de dependencias y construcción |
| JUnit 5 y Spring Test | Pruebas unitarias y de contexto |
| Postman | Pruebas manuales de endpoints |

## Arquitectura

La aplicación sigue una arquitectura por capas:

```text
Cliente HTTP
    |
    v
Controllers
    |
    v
Services
    |
    v
Repositories (Spring Data JPA)
    |
    v
PostgreSQL
```

### Responsabilidades

- **Controller:** expone los endpoints REST y valida las peticiones.
- **DTO:** define los objetos de entrada y salida de la API.
- **Service:** contiene las reglas de negocio y coordina las operaciones.
- **Repository:** realiza las consultas mediante Spring Data JPA.
- **Entity:** representa el modelo persistido en PostgreSQL.
- **Exception:** centraliza la transformación de excepciones en respuestas HTTP.

## Funcionalidades

### Gestión de clientes

- Crear un cliente.
- Obtener todos los clientes.
- Obtener un cliente por su `clienteId`.
- Actualizar un cliente.
- Eliminar un cliente y sus datos asociados.

Un cliente hereda los datos personales de `Persona` mediante una relación JPA `JOINED`.

### Gestión de cuentas

- Crear una cuenta.
- Obtener todas las cuentas.
- Obtener una cuenta por número.
- Obtener las cuentas asociadas a un cliente.
- Actualizar una cuenta.
- Eliminar una cuenta.

Los tipos admitidos son:

- `AHORRO`
- `CORRIENTE`

### Gestión de movimientos

- Registrar créditos y débitos.
- Obtener todos los movimientos.
- Obtener un movimiento por identificador.
- Obtener los movimientos de una cuenta.

Las reglas implementadas son:

- Los valores deben ser mayores que cero.
- Las cuentas inactivas no permiten movimientos.
- Un débito no puede superar el saldo disponible.
- El total diario de débitos no puede superar `1000.00`.
- Los créditos incrementan el saldo.
- Los débitos disminuyen el saldo.

### Reportes

El endpoint de reportes permite consultar los movimientos de un cliente dentro de un intervalo inclusivo de fechas. Cada registro contiene:

- Fecha del movimiento.
- Nombre del cliente.
- Número y tipo de cuenta.
- Saldo inicial de la cuenta.
- Estado de la cuenta.
- Tipo y valor del movimiento.
- Saldo disponible después del movimiento.

## Modelo de datos

El proyecto utiliza cuatro tablas principales.

```text
personas
  1
  |
  | JOINED
  v
clientes 1 -------- 0..* cuentas 1 -------- 0..* movimientos
```

| Entidad | Tabla | Relaciones |
|---|---|---|
| `Persona` | `personas` | Clase base de `Cliente` |
| `Cliente` | `clientes` | Hereda de `Persona` y puede tener cuentas |
| `Cuenta` | `cuentas` | Pertenece a un cliente y tiene movimientos |
| `Movimiento` | `movimientos` | Pertenece a una cuenta |

Los campos monetarios utilizan `NUMERIC(19,2)` y se representan en Java con `BigDecimal` para evitar errores de precisión.

## API REST

La URL base predeterminada es:

```text
http://localhost:8082
```

### Clientes

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/clientes` | Crear cliente |
| `GET` | `/clientes` | Obtener todos los clientes |
| `GET` | `/clientes/{clienteId}` | Obtener un cliente |
| `PUT` | `/clientes/{clienteId}` | Actualizar un cliente |
| `DELETE` | `/clientes/{clienteId}` | Eliminar un cliente |

Ejemplo de creación:

```json
{
  "nombre": "Laura Paez",
  "genero": "Femenino",
  "edad": 30,
  "identificacion": "1722334455",
  "direccion": "Calle Sol y Luna",
  "telefono": "0960001122",
  "clienteId": "LP004",
  "contrasena": "laurapass",
  "estado": true
}
```

### Cuentas

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/cuentas` | Crear cuenta |
| `GET` | `/cuentas` | Obtener todas las cuentas |
| `GET` | `/cuentas/{numeroCuenta}` | Obtener una cuenta |
| `GET` | `/cuentas/cliente/{clienteId}` | Obtener cuentas de un cliente |
| `PUT` | `/cuentas/{numeroCuenta}` | Actualizar una cuenta |
| `DELETE` | `/cuentas/{numeroCuenta}` | Eliminar una cuenta |

Ejemplo de creación:

```json
{
  "numeroCuenta": "230001",
  "tipoCuenta": "AHORRO",
  "saldoInicial": 750,
  "estado": true,
  "clienteId": "MM002"
}
```

### Movimientos

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/movimientos` | Registrar movimiento |
| `GET` | `/movimientos` | Obtener todos los movimientos |
| `GET` | `/movimientos/{id}` | Obtener un movimiento |
| `GET` | `/movimientos/cuenta/{numeroCuenta}` | Obtener movimientos de una cuenta |

Ejemplo de crédito:

```json
{
  "numeroCuenta": "330011",
  "tipoMovimiento": "CREDITO",
  "valor": 250
}
```

Ejemplo de débito:

```json
{
  "numeroCuenta": "330011",
  "tipoMovimiento": "DEBITO",
  "valor": 100
}
```

### Reportes

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/reportes?clienteId={id}&fechaInicio={inicio}&fechaFin={fin}` | Consultar movimientos por cliente y fechas |

Formato de fechas: `YYYY-MM-DD`.

```text
GET /reportes?clienteId=JL001&fechaInicio=2025-05-10&fechaFin=2025-05-20
```

## Configuración y ejecución

### Requisitos

- JDK 17 o superior.
- PostgreSQL.
- Maven 3.9 o superior, opcional si se utiliza el Maven Wrapper incluido.
- Docker Engine y Docker Compose v2 para el despliegue en contenedores.
- Git.

### 1. Crear la base de datos

Conéctese a PostgreSQL y cree la base definida en `application.properties`:

```sql
CREATE DATABASE microservice_db;
```

### 2. Configurar la conexión

La conexión puede configurarse con variables de entorno. Si no se definen, la aplicación conserva los valores locales predeterminados:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/microservice_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=TU_PASSWORD

```

No guardes contraseñas reales en archivos versionados.

### 3. Ejecutar la aplicación

Desde la raíz del módulo:

```bash
cd microservice_api
./mvnw spring-boot:run
```

En Windows:

```powershell
cd microservice_api
.\mvnw.cmd spring-boot:run
```

También puede generar el artefacto y ejecutarlo:

```bash
cd microservice_api
./mvnw clean package
java -jar target/microservice_api-0.0.1-SNAPSHOT.jar
```

La API queda disponible en `http://localhost:8082`.

## Despliegue con Docker Compose

Desde la raíz del repositorio:

```bash
cp .env.example .env
docker compose up --build
```

La imagen de la API se construye con Java 17 y Maven; la fase de construcción ejecuta `mvn verify`, incluidas las pruebas. Compose inicia PostgreSQL y espera a que pase su healthcheck antes de arrancar la API. La API expone readiness mediante Actuator y Compose comprueba ese estado. El servicio queda disponible en `http://localhost:8082` y PostgreSQL solo es accesible dentro de la red de Compose.

Los datos de PostgreSQL se conservan en el volumen `postgres_data` al detener los servicios:

```bash
docker compose down
```

Para eliminar también la base y todos sus datos de desarrollo:

```bash
docker compose down -v
```

`BaseDeDatos.sql` no se ejecuta automáticamente. La API crea o actualiza el esquema de esta base aislada mediante Hibernate. Los valores del `.env.example` son exclusivamente para desarrollo local; cambia la contraseña antes de usar otro entorno.

## Base de datos

El repositorio contiene `BaseDeDatos.sql` con:

- Creación y eliminación de tablas.
- Índices.
- Datos de muestra.
- Consultas de comprobación.

Spring JPA puede crear o actualizar el esquema según `spring.jpa.hibernate.ddl-auto=update`. Para entornos controlados se recomienda usar `validate` o `none` y gestionar las migraciones con Flyway o Liquibase.

Las tablas reales declaradas por las entidades son `personas`, `clientes`, `cuentas` y `movimientos`.

## Pruebas con Postman

El archivo `PruebasEndpoints.json` contiene una colección para probar clientes, cuentas, movimientos y reportes.

1. Abra Postman.
2. Seleccione **Import**.
3. Import `PruebasEndpoints.json`.
4. Cree una variable de colección o entorno denominada `URL_BASE`.
5. Asigne `http://localhost:8082`.
6. Ejecute las solicitudes en el orden indicado.

IDs disponibles en los datos de ejemplo:

| Recurso | Identificador |
|---|---|
| Cliente | `JL001`, `MM002`, `JO003` |
| Cuenta | `478758`, `495878`, `225487`, `330011` |

## Pruebas automatizadas

Ejecute todas las pruebas con:

```bash
cd microservice_api
./mvnw test
```

La suite incluye pruebas unitarias con Mockito y pruebas de integración MockMvc. Estas últimas usan H2 con el perfil `test`, por lo que no requieren PostgreSQL.

## Validaciones y manejo de errores

Las peticiones inválidas son tratadas mediante `GlobalExceptionHandler`.

Ejemplo de respuesta estructurada:

```json
{
  "timestamp": "2026-01-01T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Saldo no disponible",
  "path": "/movimientos"
}
```

Códigos utilizados:

| Situación | HTTP |
|---|---|
| Recurso inexistente | `404 Not Found` |
| Duplicado o restricción de unicidad | `409 Conflict` |
| Entrada inválida o cuenta inactiva | `400 Bad Request` |
| Saldo insuficiente o cupo diario excedido | `400 Bad Request` |
| Error interno no controlado | `500 Internal Server Error` |
| Validaciones Bean Validation | `400 Bad Request` |

## Estructura del proyecto

```text
ProyectoJavaMicroservicesV2/
├── BaseDeDatos.sql
├── compose.yaml
├── .env.example
├── PruebasEndpoints.json
├── README.md
└── microservice_api/
  ├── Dockerfile
  ├── .dockerignore
    ├── pom.xml
    ├── mvnw
    ├── mvnw.cmd
    └── src/
        ├── main/
        │   ├── java/com/tcs/microservice_api/
        │   │   ├── controller/
        │   │   ├── dto/
        │   │   ├── entity/
        │   │   ├── exception/
        │   │   ├── repository/
        │   │   └── service/
        │   └── resources/
        │       └── application.properties
        └── test/
            └── java/com/tcs/microservice_api/
```

## Consideraciones de seguridad

Esta implementación es adecuada para fines académicos o de desarrollo. Antes de publicar un entorno productivo deben incorporarse al menos las siguientes mejoras:

- Hashear contraseñas con BCrypt u otro algoritmo seguro.
- Usar Spring Security y autenticación basada en tokens.
- No incluir contraseñas ni credenciales reales en configuración o archivos versionados.
- Externalizar secretos mediante variables de entorno o un gestor de secretos.
- Cambiar `ddl-auto=update` por migraciones versionadas.
- Añadir autorización por roles.
- Registrar auditoría de movimientos y operaciones administrativas.
- Configurar límites de tasa y protección contra abuso.

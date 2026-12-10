# API de Biblioteca Universitaria

API RESTful para gestionar el catálogo de libros, los usuarios y los préstamos y devoluciones de una biblioteca universitaria. Incluye autenticación sin sesión con JWT y control de acceso por roles (ADMIN y USUARIO).

Proyecto de la **Evaluación final de Desarrollo de los Componentes del Negocio** (IDAT).

**Integrantes:** _(Cardalcha Angulo Miguel Angel,
Juarez Edeguardo Cesar Manuel,
Rivales De La Cruz Gean Martín
)_

## Tecnologías

- Java 21 y Spring Boot 4.1.3 (Maven)
- Spring Web, Spring Data JPA e Hibernate
- MySQL 8 (base relacional) y MongoDB (base no relacional)
- Spring Security con JWT (jjwt 0.12.6): token de acceso y token de refresco
- Validación con Jakarta Validation y manejo de errores centralizado (`@RestControllerAdvice`)
- Swagger / OpenAPI (springdoc) y colección de Postman
- Consumo de una API externa: Open Library

## Requisitos previos

| Herramienta | Versión |
|---|---|
| JDK | 21 |
| MySQL Server | 8.x |
| MongoDB Community | 7 u 8 |
| Maven | Incluido (`mvnw`) |

## Instalación y ejecución

1. **Obtener el proyecto**: clonar el repositorio (o descomprimir el .zip si se entregó así) y abrir la carpeta en IntelliJ IDEA.

   ```bash
   git clone https://github.com/angelcardalchaangulo3-netizen/bibliotecauniversitaria
   ```

2. **Crear la base de datos MySQL**

   ```sql
   CREATE DATABASE biblioteca_db;
   ```

   Las tablas las crea Hibernate automáticamente al arrancar (`ddl-auto=update`).

   Opcionalmente se puede cargar la base con datos de ejemplo importando `database/biblioteca_db.sql` (MySQL Workbench: *Server → Data Import*). La colección de MongoDB de ejemplo está en `database/actividad_prestamos.json` (MongoDB Compass: *Import Data*).

3. **Configurar la contraseña de MySQL**

   Copia el archivo `src/main/resources/application-local.properties.example` con el nombre `application-local.properties` (en la misma carpeta) y escribe tu usuario y contraseña de MySQL. Este archivo no se sube a GitHub.

   ```properties
   spring.datasource.username=root
   spring.datasource.password=TU_CONTRASENA
   ```

4. **Iniciar MongoDB** en su puerto por defecto (`27017`). La base `biblioteca_mongo` y la colección `actividad_prestamos` se crean solas al guardar el primer registro.

5. **Ejecutar la aplicación**

   ```bash
   ./mvnw spring-boot:run
   ```

   En Windows: `mvnw.cmd spring-boot:run`. También se puede ejecutar desde IntelliJ IDEA con la clase `BibliotecauniversitariaApplication`.

6. **Abrir la documentación**: <http://localhost:8080/swagger-ui.html>

### Usuario administrador inicial

Al arrancar se crean los roles `ADMIN` y `USUARIO`, y este administrador:

| Correo | Contraseña |
|---|---|
| admin@biblioteca.com | admin123 |

Todo usuario que se registra por `POST /api/usuarios/registro` recibe únicamente el rol `USUARIO`.

## Diagrama de entidades

```mermaid
erDiagram
    USUARIOS ||--o{ PRESTAMOS : realiza
    LIBROS ||--o{ PRESTAMOS : "es prestado en"
    USUARIOS }o--o{ ROLES : "usuario_rol"

    USUARIOS {
        bigint id PK
        varchar nombre
        varchar correo UK
        varchar contrasena
    }
    ROLES {
        bigint id PK
        varchar nombre UK
    }
    LIBROS {
        bigint id PK
        varchar titulo
        varchar autor
        varchar isbn UK
        int stock
    }
    PRESTAMOS {
        bigint id PK
        date fecha_prestamo
        date fecha_devolucion
        varchar estado
        bigint usuario_id FK
        bigint libro_id FK
    }
```

Relaciones: **Usuario - Rol** (muchos a muchos, tabla `usuario_rol`), **Usuario - Préstamo** (uno a muchos) y **Libro - Préstamo** (uno a muchos).

MongoDB guarda la colección `actividad_prestamos`, con un documento por cada préstamo o devolución (acción, usuario, libro y fecha).

## Estructura del proyecto

```
src/main/java/com/biblioteca/bibliotecauniversitaria
├── config        Seguridad, Swagger y datos iniciales
├── controller    Endpoints REST
├── document      Documentos de MongoDB
├── dto           Objetos de entrada y salida (con validaciones)
├── entity        Entidades JPA
├── exception     Excepciones y manejador global de errores
├── mapper        Conversión entre entidades y DTOs
├── mongo         Repositorio de MongoDB
├── repository    Repositorios Spring Data JPA
├── security      JWT, filtro y manejo de 401/403
└── service       Lógica de negocio (incluye la transacción de préstamos)
```

## Seguridad

1. El usuario inicia sesión en `POST /api/auth/login` y recibe un `accessToken` (dura 30 minutos) y un `refreshToken` (dura 7 días).
2. En cada petición se envía la cabecera `Authorization: Bearer <accessToken>`.
3. Con `POST /api/auth/refresh` se obtiene un nuevo `accessToken` sin volver a escribir la contraseña.
4. Las contraseñas se guardan encriptadas con BCrypt.
5. Sin token la API responde **401**. Con token pero sin el rol necesario responde **403**.

## Endpoints

| Método | Ruta | Quién puede usarla | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Iniciar sesión |
| POST | `/api/auth/refresh` | Público | Renovar el token de acceso |
| POST | `/api/usuarios/registro` | Público | Registrar usuario (rol USUARIO) |
| GET | `/api/usuarios` | ADMIN | Listar usuarios |
| GET | `/api/usuarios/{id}` | ADMIN | Buscar usuario por id |
| GET | `/api/libros` | Con sesión | Listar libros |
| GET | `/api/libros/{id}` | Con sesión | Buscar libro por id |
| GET | `/api/libros/filtrar?titulo=` | Con sesión | Filtrar por título |
| GET | `/api/libros/disponibles` | Con sesión | Libros con stock |
| POST | `/api/libros` | ADMIN | Registrar libro |
| PUT | `/api/libros/{id}` | ADMIN | Actualizar libro |
| DELETE | `/api/libros/{id}` | ADMIN | Eliminar libro |
| POST | `/api/prestamos` | ADMIN | Registrar préstamo (transacción) |
| PUT | `/api/prestamos/{id}/devolucion` | ADMIN | Registrar devolución |
| GET | `/api/prestamos` | ADMIN | Listar préstamos |
| GET | `/api/prestamos/usuario/{id}` | ADMIN | Préstamos de un usuario |
| GET | `/api/prestamos/mis-prestamos` | Con sesión | Historial del usuario autenticado |
| GET | `/api/actividad` | ADMIN | Historial en MongoDB |
| GET | `/api/externo/libros/isbn/{isbn}` | Con sesión | Consulta síncrona a Open Library |
| GET | `/api/externo/libros/buscar?titulo=` | Con sesión | Consulta asíncrona a Open Library |

## Aspectos técnicos destacados

- **Transacción:** `PrestamoService.registrar` crea el préstamo y descuenta el stock con `@Transactional`; si algo falla, no se guarda ninguno de los dos cambios.
- **Consultas personalizadas:** `findByTituloContainingIgnoreCase` (método derivado) y `buscarDisponibles` (con `@Query`).
- **API externa:** la consulta por ISBN es síncrona (`RestClient`); la búsqueda por título es asíncrona (`CompletableFuture`).
- **Errores centralizados:** una sola clase responde con el mismo formato JSON para los códigos 400, 401, 403, 404, 409 y 503.

## Ejemplos de entrada y salida

### Iniciar sesión

`POST /api/auth/login`

```json
{
  "correo": "admin@biblioteca.com",
  "contrasena": "admin123"
}
```

Respuesta `200`:

```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  "tipo": "Bearer"
}
```

### Registrar un libro (ADMIN)

`POST /api/libros`

```json
{
  "titulo": "Cien años de soledad",
  "autor": "Gabriel García Márquez",
  "isbn": "978-0307474728",
  "stock": 5
}
```

Respuesta `201`:

```json
{
  "id": 1,
  "titulo": "Cien años de soledad",
  "autor": "Gabriel García Márquez",
  "isbn": "978-0307474728",
  "stock": 5
}
```

### Registrar un préstamo (ADMIN)

`POST /api/prestamos`

```json
{
  "usuarioId": 2,
  "libroId": 1
}
```

Respuesta `201`:

```json
{
  "id": 1,
  "fechaPrestamo": "2026-12-08",
  "fechaDevolucion": null,
  "estado": "ACTIVO",
  "usuarioId": 2,
  "usuarioNombre": "Miguel",
  "libroId": 1,
  "libroTitulo": "Cien años de soledad"
}
```

### Error de validación

`POST /api/libros` con el título vacío. Respuesta `400`:

```json
{
  "fecha": "2026-12-08T21:34:04.1655555",
  "estado": 400,
  "mensaje": "Hay datos inválidos en la petición",
  "detalles": {
    "titulo": "El título es obligatorio"
  }
}
```

## Pruebas

- **Postman:** importar `postman/Biblioteca_Universitaria.postman_collection.json` y ejecutar **Run collection**. Las 7 carpetas cubren autenticación, usuarios, libros, préstamos, MongoDB, API externa y seguridad por roles, con pruebas automáticas de los códigos de respuesta (200, 201, 400, 401, 403, 404 y 409).
- **Swagger:** <http://localhost:8080/swagger-ui.html>. Se inicia sesión con `POST /api/auth/login`, se pulsa **Authorize** y se pega el `accessToken`.

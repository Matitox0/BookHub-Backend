# BookHub Backend (EP3)

API REST de BookHub construida con **Spring Boot**, **Spring Security + JWT**, **JPA** y **PostgreSQL**. Swagger UI está disponible en `/swagger-ui/index.html`.

## Requisitos

- Java 21 (coincide con la imagen de construcción Docker).
- PostgreSQL, por ejemplo Neon.

## Variables de entorno

Copia `.env.example` a `.env` (no se sube a Git) o define las variables en el entorno:

| Variable | Obligatoria | Descripción |
|---|---|---|
| `PGHOST`, `PGDATABASE`, `PGUSER`, `PGPASSWORD` | Sí | Conexión a PostgreSQL/Neon. En Neon usa también `PGSSLMODE=require` y `PGCHANNELBINDING=require`. También se aceptan `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. |
| `JWT_SECRET` | Sí | Clave Base64 aleatoria de al menos 32 bytes. Genera una con `openssl rand -base64 32`. |
| `JWT_EXPIRATION` | No | Duración del access token en ms; 15 minutos por defecto. |
| `JWT_REFRESH_EXPIRATION` | No | Duración del refresh token en ms; 7 días por defecto. |
| `SEED_PASSWORD` | No | Clave para crear las cuentas demo admin, vendedor y cliente. Si falta, no se crean cuentas demo nuevas y se conservan las existentes. |
| `CORS_ORIGINS` | No | Orígenes frontend permitidos, separados por coma. El blueprint incluye el dominio activo de Vercel y el dominio esperado de Render. |

## Ejecutar

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
./mvnw test                   # Windows: .\mvnw.cmd test
```

Hibernate crea o actualiza el esquema. `DataInitializer` agrega roles, catálogos y libros demo faltantes sin duplicar libros por título y autor.

## Autenticación JWT

1. `POST /api/v1/auth/login` o `/api/v1/auth/register` devuelve access token y refresh token.
2. Envía `Authorization: Bearer <token>` en las rutas protegidas.
3. Renueva el par de tokens con `POST /api/v1/auth/refresh`; un refresh token no sirve para acceder a recursos protegidos.

## Roles y permisos

| Recurso | Acceso |
|---|---|
| Lectura de libros, categorías, editoriales y catálogos | Público |
| Crear pedidos y consultar historial propio | CLIENTE, ADMIN |
| Consultar pedidos | VENDEDOR, ADMIN |
| Escribir catálogo, administrar usuarios y cambiar estados de pedidos | ADMIN |

El rol VENDEDOR dispone de un panel de consulta en el frontend: puede revisar productos/detalle y pedidos/detalle sin permisos de escritura.

## Endpoints principales (`/api/v1`)

- `auth`: `POST /register`, `POST /login`, `POST /refresh`, `GET /me`.
- `libros`: CRUD, descuento 0–99 y precio final calculado.
- `categorias`, `editoriales`: CRUD.
- `usuarios`: CRUD de administración.
- `pedidos`: crear, listar, detalle, historial propio, cambiar estado y eliminar.
- `catalogos`: métodos de pago, estados, regiones y comunas.

OpenAPI JSON: `/v3/api-docs`. Swagger UI: `/swagger-ui/index.html`.

## Despliegue en Render

El blueprint usa Docker y necesita `PGHOST`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`, `JWT_SECRET` y el origen real del frontend en `CORS_ORIGINS`. `SEED_PASSWORD` solo es necesaria para crear cuentas demo nuevas. No subas `.env` ni contraseñas reales a Git; rota cualquier clave que haya sido expuesta.

## Documentación de la entrega

El ERS, manual, matriz de pauta, documentación OpenAPI e integración frontend/backend están en la [carpeta docs del repositorio frontend](https://github.com/Matitox0/BookHub-React/tree/main/docs). La API en ejecución publica Swagger UI en `/swagger-ui/index.html` y OpenAPI JSON en `/v3/api-docs`.

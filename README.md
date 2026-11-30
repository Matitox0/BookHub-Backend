# BookHub Backend (EP3)

API REST de BookHub construida con **Spring Boot**, **Spring Security + JWT**, **JPA** y **PostgreSQL**.
Documentación interactiva con **Swagger UI** en `/swagger-ui/index.html` (la raíz `/` redirige allí).

## Requisitos
- Java 17+
- PostgreSQL (por ejemplo Neon)

## Variables de entorno
Copia `.env.example` como `.env` (no se sube al repositorio) o defínelas en el entorno:

| Variable | Obligatoria | Descripción |
|---|---|---|
| `DB_URL` | Sí | `jdbc:postgresql://HOST:5432/BD?sslmode=require` |
| `DB_USERNAME` / `DB_PASSWORD` | Sí | Credenciales de la base de datos |
| `JWT_SECRET` | **Sí** | Secreto Base64 para firmar JWT. Genera uno con `openssl rand -base64 32` |
| `JWT_EXPIRATION` | No | Vida del access token en ms (15 min por defecto) |
| `JWT_REFRESH_EXPIRATION` | No | Vida del refresh token en ms (7 días por defecto) |
| `SEED_PASSWORD` | No | Clave de los usuarios demo (por defecto `123456`; cámbiala en producción) |
| `CORS_ORIGINS` | No | Orígenes permitidos separados por coma (por defecto `*`) |

## Ejecutar
```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
./mvnw test                   # pruebas unitarias
```
El esquema se crea/actualiza automáticamente (`ddl-auto=update`) y `DataInitializer` siembra roles,
estados, métodos de pago y tres usuarios demo: `admin@bookhub.cl`, `vendedor@bookhub.cl`, `cliente@bookhub.cl`.

## Autenticación (JWT)
1. `POST /api/v1/auth/login` o `/auth/register` → devuelve `token` (access) y `refreshToken`.
2. Enviar `Authorization: Bearer <token>` en cada petición protegida.
3. Cuando el access token expira (401), `POST /api/v1/auth/refresh` con `{ "refreshToken": "..." }`
   entrega un nuevo par de tokens. Un refresh token no sirve para acceder a recursos.

## Roles y permisos
| Recurso | Acceso |
|---|---|
| `GET` libros, categorías, editoriales, catálogos | Público |
| `POST /pedidos`, `GET /pedidos/mis-pedidos` | CLIENTE, ADMIN |
| `GET /pedidos`, `GET /pedidos/{id}` | VENDEDOR, ADMIN |
| Escritura de libros/categorías/editoriales, usuarios, estado de pedidos | ADMIN |

## Endpoints principales (`/api/v1`)
- `auth`: `POST /register`, `POST /login`, `POST /refresh`
- `libros`: CRUD (incluye `descuento` 0–99 y `precioFinal` calculado)
- `categorias`, `editoriales`: CRUD
- `usuarios`: CRUD (ADMIN)
- `pedidos`: crear, listar, detalle, mis pedidos, `PUT /{id}/estado?idEstado=`
- `catalogos`: métodos de pago, estados, regiones y comunas

## Errores
Respuesta JSON `{ timestamp, status, error }`: 400 validación, 401 no autenticado/token expirado,
403 sin permisos, 404 no encontrado, 409 conflicto de integridad, 500 error interno.

## Despliegue en Render (Docker)
Usa el `Dockerfile` y `render.yaml`. Configura `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
(`JWT_SECRET` se genera automáticamente) y, idealmente, `CORS_ORIGINS` con la URL del frontend.

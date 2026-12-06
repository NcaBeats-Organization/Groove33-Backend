# Groove33 Backend

Backend Spring Boot 4.2 / Java 25 para la tienda de vinilos Groove33.

## Stack

- Spring Boot 4.2, Java 25, Maven.
- Spring Data JPA + Hibernate, PostgreSQL 17 Alpine.
- Flyway para migraciones.
- Spring Security, JWT access/refresh en cookies HttpOnly.
- OAuth2 Google gestionado por el backend (BFF).
- Lombok, MapStruct, Bean Validation.
- Springdoc / Swagger UI.
- Fintoc Checkout Sessions v2 para pagos.
- Docker Compose + Dockerfile multi-stage.

## Estructura

```text
entity → repository → service → mapper → controller
```

Incluye DTO request/response, validadores custom (`@ValidRun`, `@AllowedEmailDomain`), manejo global de errores y auditoría JPA.

## Configuración local

1. Copia `.env.example` a `.env`.
2. Completa `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `FINTOC_API_KEY` y `FINTOC_WEBHOOK_SECRET`.
3. Levanta PostgreSQL y la API:

```bash
docker compose up --build
```

La API queda en `http://localhost:8080` y Swagger en
`http://localhost:8080/swagger-ui.html`.

### Google Cloud

En el cliente OAuth 2.0 de tipo **Aplicación web**, agrega:

```text
Origen JavaScript autorizado: http://localhost:3000
URI de redirección autorizado: http://localhost:8080/login/oauth2/code/google
```

El backend maneja el callback, crea/vincula el usuario y redirige al frontend.
Google no está sujeto a la restricción de dominios; el login normal con
email/contraseña sí acepta solo `@duoc.cl`, `@profesor.duoc.cl` y `@gmail.com`.

### Fintoc

- `FINTOC_API_KEY=sk_test_...` para sandbox.
- Webhook: `POST /api/v1/webhooks/fintoc`, con `FINTOC_WEBHOOK_SECRET`.
- Si no hay API key, el checkout usa un pago simulado y redirige a la página
  de éxito, para que el frontend pueda probarse sin credenciales.
- El webhook valida `Fintoc-Signature` (HMAC SHA-256 + timestamp) y es idempotente.

## Usuarios seed

Con `APP_SEED_ENABLED=true` (solo demo/dev):

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | admin@duoc.cl | Admin123 |
| VENDEDOR | vendedor1@duoc.cl | Vende123 |
| VENDEDOR | vendedor2@duoc.cl | Vende456 |
| CLIENTE | cliente@gmail.com | Cliente1 |

El seed carga 25 discos, 7 blogs, pedidos, wishlist, una reserva, regiones/comunas,
categorías y una wallet de cliente con saldo de bienvenida.

## Roles y permisos

- Público: catálogo, categorías, blogs publicados, regiones/comunas, contacto,
  newsletter, login/registro, refresh y webhook Fintoc.
- `CLIENTE`: perfil, carrito, pedidos propios, reservas, wishlist, direcciones y wallet.
- `VENDEDOR`: CRUD de sus propios productos/stock, pedidos con sus discos.
- `ADMIN`: usuarios, roles, catálogo completo, pedidos, blogs, dashboard y ajustes de wallet.

La API es default-deny; además hay `@PreAuthorize` para ownership.

## Endpoints principales

- `POST /api/v1/auth/register`, `/login`, `/refresh`, `/logout`
- `GET /api/v1/auth/me`, `PUT /api/v1/auth/profile`, `DELETE /api/v1/auth/account`
- `GET /api/v1/products`, `/products/{slug}`, `/products/featured`, `/products/offers`
- `GET /api/v1/categories`, `/categories/{slug}`
- `GET /api/v1/blogs`, `/blogs/{slug}`
- `GET/POST/PUT/DELETE /api/v1/cart`
- `POST /api/v1/orders`, `GET /api/v1/orders`, `/orders/{orderNumber}`
- `GET /api/v1/wallet`
- `GET/POST/PUT/DELETE /api/v1/addresses`
- `GET/POST/DELETE /api/v1/wishlist`
- `POST /api/v1/contact`, `/newsletter`
- `GET /api/v1/admin/dashboard`, `/admin/orders`, `/admin/products`, `/admin/users`, `/admin/blogs`
- `GET /api/v1/vendor/dashboard`, `/vendor/products`, `/vendor/orders`
- `POST /api/v1/webhooks/fintoc`

## Pruebas

```bash
./mvnw test
./mvnw -DskipTests package
```

Los tests usan H2 en modo PostgreSQL para validar contexto, seed y flujo
login → carrito → checkout → dashboard de roles.

## Notas de seguridad

- Contraseñas con BCrypt (strength 12).
- Access token 15 min; refresh rotativo 7 días con detección de reutilización.
- Cookies `HttpOnly`, `SameSite`, `Secure` configurable.
- CORS con credenciales para el frontend.
- CSRF deshabilitado porque la autenticación web usa cookies `SameSite` y la API
  no expone formularios cross-site; si se despliega en un dominio compartido con
  terceros, se recomienda agregar un token CSRF.

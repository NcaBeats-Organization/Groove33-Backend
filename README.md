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

## Despliegue

La guía para Vercel + Render + Neon está en [DEPLOY.md](DEPLOY.md).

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
Google acepta cuentas de cualquier dominio, pero el cliente OAuth de Google
Cloud igual necesita el redirect URI y el origen JavaScript configurados. El
login con email/contraseña solo acepta `@duoc.cl`, `@profesor.duoc.cl` y
`@gmail.com`. En Render/Vercel, Google puede rechazar dominios públicos como
`onrender.com` o `vercel.app`; revisar `DEPLOY.md`.

### Uploads a R2

El backend genera URLs prefirmadas para subir imágenes directamente a R2.

```env
R2_ACCOUNT_ID=
R2_ACCESS_KEY_ID=
R2_SECRET_ACCESS_KEY=
R2_BUCKET=groove33-vinyl-images
R2_PUBLIC_BASE_URL=https://pub-...r2.dev
R2_UPLOAD_EXPIRATION_MINUTES=10
UPLOAD_CLEANUP_ENABLED=true
UPLOAD_CLEANUP_AFTER=24h
UPLOAD_CLEANUP_INTERVAL_MS=21600000
```

- `POST /api/v1/uploads/presign`
- `POST /api/v1/uploads/complete`

Scopes disponibles: `PRODUCT_COVER`, `CATEGORY_IMAGE`, `BLOG_COVER`.
Tipos permitidos: JPG, PNG, WebP y AVIF. Máximo 10 MB.
El bucket debe permitir `PUT` y el header `Content-Type` desde el origen del frontend.

El backend registra cada subida en `upload_assets`:

- al reemplazar una imagen de producto o blog, borra la anterior de R2;
- al eliminar un producto sin pedidos, borra su imagen;
- al eliminar un producto con pedidos, conserva la imagen para el historial;
- al eliminar un blog, borra su portada;
- un job borra los uploads que nunca se vincularon después de `UPLOAD_CLEANUP_AFTER`.

Con Neon free conviene `UPLOAD_CLEANUP_INTERVAL_MS=21600000` (6 h) para no
despertar la base cada hora.

Si corrés con `./mvnw spring-boot:run`, `.env` no se carga solo. Usá Docker Compose
o exportá las variables (`set -a; source .env; set +a`). Los valores con espacios
deben ir entre comillas en `.env` para que `source` funcione.

### Fintoc

- `FINTOC_API_KEY=sk_test_...` para sandbox.
- `FINTOC_API_URL=https://api.fintoc.com`, `FINTOC_SUCCESS_URL` y
  `FINTOC_CANCEL_URL` (páginas del frontend a las que vuelve el navegador).
- Webhook: `POST /api/v1/webhooks/fintoc`, con `FINTOC_WEBHOOK_SECRET`.
- Procesa eventos cuyo tipo contenga `succeeded` (pago aprobado) o
  `failed`/`cancel` (pago rechazado o cancelado).
  `checkout_session.expired` no está manejado actualmente.
- Firma: header `Fintoc-Signature: t=...,v1=...`; HMAC SHA-256 de
  `timestamp.rawBody` con tolerancia de 5 minutos. Es idempotente por event id.
- Si no hay API key, el checkout falla con `fintoc_not_configured`; no se
  simula un pago exitoso.

### Seguimiento demo

Con `APP_DEMO_FULFILLMENT_ENABLED=true` el backend avanza los pedidos pagados:

```text
PAID → PREPARING → SHIPPED → IN_TRANSIT → DELIVERED
```

- Job cada `15s` (`APP_DEMO_FULFILLMENT_POLL_MS`).
- Cada paso espera `30s` (`APP_DEMO_FULFILLMENT_STEP_DELAY`).
- Es una simulación académica: no hay transportista ni logística real.
- Los tests desactivan el job para que no altere los estados.
- En Render/Neon free dejar `APP_DEMO_FULFILLMENT_ENABLED=false` para no
  mantener la base despierta con consultas cada 15 segundos.

## Usuarios seed

Con `APP_SEED_ENABLED=true` (solo demo/dev):

| Rol | Email | Contraseña | Empresa |
|---|---|---|---|
| ADMIN | admin@duoc.cl | Admin123 | — |
| VENDEDOR | vendedor1@duoc.cl | Vende123 | Surco Records |
| VENDEDOR | vendedor2@duoc.cl | Vende456 | Cordillera Discos |
| VENDEDOR | vendedor3@duoc.cl | Vende789 | Frecuencia Austral |
| CLIENTE | cliente@gmail.com | Cliente1 | — |

El seed carga 88 discos distribuidos entre tres empresas vendedoras
(Surco Records, Cordillera Discos y Frecuencia Austral), 12 categorías, 7 blogs, pedidos con
historial de seguimiento y regiones/comunas. Las portadas nuevas se sirven
desde el CDN de Deezer; las antiguas permanecen en R2.

## Roles y permisos

- Público: catálogo, categorías, blogs publicados, regiones/comunas, contacto,
  login/registro, refresh y webhook Fintoc.
- `CLIENTE`: perfil, carrito, pedidos propios y direcciones.
- `VENDEDOR`: CRUD de sus propios productos/stock, pedidos con sus discos.
  En pedidos solo ve sus propios ítems y el estado; no recibe datos personales
  del cliente, dirección, total del pedido ni envío.
- `ADMIN`: usuarios, vendedores, catálogo completo, pedidos, blogs y dashboard.
  Las cuentas ADMIN solo tienen datos de acceso (email/contraseña), se asignan desde la
  base de datos o el backend y no se crean desde el panel.

Todo producto debe tener un vendedor. El admin debe seleccionarlo al crear el
producto; después no puede editar productos con vendedor, solo eliminarlos del
catálogo (soft delete).

La API es default-deny; además hay `@PreAuthorize` para ownership.

## Endpoints principales

- `POST /api/v1/auth/register`, `/login`, `/refresh`, `/logout`
- `GET /api/v1/auth/session` (estado de sesión sin 401 para visitantes anónimos)
- `GET /api/v1/auth/me`, `PUT /api/v1/auth/profile`, `DELETE /api/v1/auth/account`
- `PUT /api/v1/auth/credentials` (solo ADMIN: email y contraseña propios)
- `GET /api/v1/products`, `/products/{slug}`, `/products/featured`
- `GET /api/v1/categories`
- `GET /api/v1/regions`, `/regions/{id}/comunas`
- `GET /api/v1/shipping/quote?subtotal=...`
- `GET /api/v1/blogs`, `/blogs/{slug}`
- `GET/POST/PUT/DELETE /api/v1/cart`, `POST /api/v1/cart/by-slug`
- `POST /api/v1/orders`, `GET /api/v1/orders`, `/orders/{orderNumber}`
- `GET/POST/PUT/DELETE /api/v1/addresses`
- `POST /api/v1/contact`
- `POST /api/v1/uploads/presign`, `/uploads/complete`
- `GET /api/v1/admin/dashboard`, `/admin/orders`, `/admin/orders/{orderNumber}`, `/admin/products`, `/admin/users`, `/admin/blogs`, `/admin/contact`
- `POST/PUT /api/v1/admin/vendors`
- `POST/PUT/DELETE /api/v1/admin/products`, `/admin/users`, `/admin/blogs`
- `PATCH /api/v1/admin/products/{id}/stock`
- `PATCH /api/v1/admin/contact/{id}/read`
- `GET /api/v1/vendor/dashboard`, `/vendor/orders`, `/vendor/orders/{orderNumber}`
- `GET/POST/PUT/DELETE /api/v1/vendor/products`
- `PATCH /api/v1/vendor/products/{id}/stock`
- `POST /api/v1/webhooks/fintoc`

## Pruebas

```bash
./mvnw test
./mvnw -DskipTests package
```

Los tests usan H2 en modo PostgreSQL para validar contexto, seed, envío,
transiciones de estado y flujo login → carrito → checkout → dashboard de roles.

## Notas de seguridad

- Contraseñas con BCrypt (strength 12).
- Access token 15 min; refresh rotativo 7 días con detección de reutilización.
- Cookies `HttpOnly`, `SameSite`, `Secure` configurable.
- CORS con credenciales para el frontend.
- CSRF deshabilitado porque la autenticación web usa cookies `SameSite` y la API
  no expone formularios cross-site; si se despliega en un dominio compartido con
  terceros, se recomienda agregar un token CSRF.

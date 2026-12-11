# Despliegue: Vercel + Render + Neon

Arquitectura:

```text
Vercel (Next.js) ──> Render (Spring Boot) ──> Neon (PostgreSQL)
                         │
                         ├── Cloudflare R2 (imágenes)
                         ├── Google OAuth
                         └── Fintoc (pagos)
```

## 1. Neon

Crear un proyecto y una base. En el botón **Connect** elegir **JDBC** si está
disponible; si solo aparece la URI, convertirla.

Neon entrega algo así:

```text
postgresql://neondb_owner:CLAVE@ep-xxx.us-east-2.aws.neon.tech/neondb?sslmode=require
```

Spring necesita:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://ep-xxx.us-east-2.aws.neon.tech/neondb?sslmode=require
SPRING_DATASOURCE_USERNAME=neondb_owner
SPRING_DATASOURCE_PASSWORD=CLAVE
```

Reglas:

- `jdbc:postgresql://`, no `postgresql://`.
- Usuario y contraseña van separados, no dentro de la URL.
- Neon exige SSL: `?sslmode=require`.
- Si la contraseña tiene caracteres especiales, dejarla en la variable separada.
- Para una base existente, usar una base nueva o limpiar el esquema; Flyway corre
  las migraciones V1–V40 y Hibernate valida el esquema.

### Directa vs pooled

Neon ofrece dos puertas de entrada a la misma base:

- **Directa**: la app se conecta directo a PostgreSQL. En el plan gratis hay
  ~105 conexiones directas disponibles con 0.25 CU.
- **Pooled**: la app se conecta a un pooler (PgBouncer) y el pooler multiplexa
  muchas conexiones de app sobre pocas conexiones reales a PostgreSQL. El host
  tiene `-pooler`.

Analogía: el pooler es una recepción con una cola. Pueden entrar miles de
clientes, pero solo unos pocos pasan al mostrador a la vez. No son 10.000
consultas simultáneas; son 10.000 conexiones de clientes esperando turno.

Para este proyecto Hikari usa como máximo **5 conexiones**, así que la conexión
directa alcanza de sobra. Es la opción más simple para el lunes porque Flyway
corre sin pasar por el pooler.

Si se usa pooled:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://ep-xxx-pooler.us-east-2.aws.neon.tech/neondb?sslmode=require
SPRING_FLYWAY_URL=jdbc:postgresql://ep-xxx.us-east-2.aws.neon.tech/neondb?sslmode=require
SPRING_FLYWAY_USER=neondb_owner
SPRING_FLYWAY_PASSWORD=CLAVE
```

Así la app usa el pooler y las migraciones van por la conexión directa.

### Hikari para Neon gratis

```env
SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=0
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=5
SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT=10000
SPRING_DATASOURCE_HIKARI_IDLE_TIMEOUT=300000
SPRING_DATASOURCE_HIKARI_MAX_LIFETIME=1800000
```

Neon suspende el cómputo a los 5 minutos de inactividad. Con `minimumIdle=0` no
mantenés conexiones vivas innecesariamente. El primer request después de la
suspensión puede tardar 0,5–2 segundos; por eso el timeout de conexión es 10 s.

## 2. Render

Crear un **Web Service** desde el repo del backend:

- Runtime: Docker.
- Dockerfile: `Dockerfile`.
- Health check path: `/actuator/health`.

El `Dockerfile` usa `PORT` para el healthcheck; Render puede asignar 10000 o el
puerto que corresponda. La app ya escucha en `${PORT:8080}`.

### Variables de entorno

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://HOST/DB?sslmode=require
SPRING_DATASOURCE_USERNAME=USUARIO
SPRING_DATASOURCE_PASSWORD=CLAVE
SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE=0
SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE=5
SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT=10000

JWT_SECRET=un-secreto-de-32-bytes-o-mas
COOKIE_SECURE=true
COOKIE_DOMAIN=
COOKIE_ACCESS_SAME_SITE=None
COOKIE_REFRESH_SAME_SITE=None

APP_FRONTEND_URL=https://TU-FRONTEND.vercel.app
APP_CORS_ALLOWED_ORIGINS=https://TU-FRONTEND.vercel.app
APP_SEED_ENABLED=true

GOOGLE_CLIENT_ID=...
GOOGLE_CLIENT_SECRET=...

R2_ACCOUNT_ID=...
R2_ACCESS_KEY_ID=...
R2_SECRET_ACCESS_KEY=...
R2_BUCKET=groove33-vinyl-images
R2_PUBLIC_BASE_URL=https://pub-....r2.dev
UPLOAD_CLEANUP_ENABLED=true
UPLOAD_CLEANUP_AFTER=24h
UPLOAD_CLEANUP_INTERVAL_MS=3600000

FINTOC_API_KEY=...
FINTOC_WEBHOOK_SECRET=...
FINTOC_SUCCESS_URL=https://TU-FRONTEND.vercel.app/pago/exitoso
FINTOC_CANCEL_URL=https://TU-FRONTEND.vercel.app/pago/fallido
```

`APP_CORS_ALLOWED_ORIGINS` acepta varios orígenes separados por coma, por ejemplo
producción y previews de Vercel. Usar orígenes exactos; no `*` con credenciales.

### Cookies cross-site

Vercel y Render por defecto usan dominios distintos (`*.vercel.app` y
`*.onrender.com`). Las cookies `SameSite=Lax` o `Strict` no se envían en fetch
cross-site. Por eso, con dominios por defecto:

```env
COOKIE_SECURE=true
COOKIE_ACCESS_SAME_SITE=None
COOKIE_REFRESH_SAME_SITE=None
```

`SameSite=None` exige `Secure` y HTTPS. Render ya da HTTPS.

Si se usan dominios propios bajo el mismo dominio (por ejemplo
`app.midominio.cl` y `api.midominio.cl`), se pueden dejar `Lax` y `Strict`.

## 3. Vercel

Importar el repo del frontend:

- Framework: Next.js.
- Build: `pnpm build`.
- Install: `pnpm install`.
- Node: 22 o superior.

Variable:

```env
NEXT_PUBLIC_API_URL=https://TU-BACKEND.onrender.com
```

Sin barra final. `NEXT_PUBLIC_*` se inyecta en **build time**; si cambia, hay que
redeployar.

`next.config.ts` ya permite imágenes de `**.r2.dev`, Google y Deezer. Si se usa
un dominio propio para R2, agregarlo en `images.remotePatterns`.

### Previews de Vercel

Cada preview tiene una URL distinta. Para probar previews, agregar esa URL a
`APP_CORS_ALLOWED_ORIGINS` o usar temporalmente `https://*.vercel.app`. Para la
entrega final, dejar solo el dominio de producción.

## 4. Servicios externos

### Google OAuth

En Google Cloud, agregar:

```text
Origen JavaScript autorizado: https://TU-FRONTEND.vercel.app
URI de redirección autorizado: https://TU-BACKEND.onrender.com/login/oauth2/code/google
```

### R2

El bucket debe permitir `PUT` y el header `Content-Type` desde el origen de
Vercel. Las imágenes públicas se sirven por `R2_PUBLIC_BASE_URL`; si se usa un
dominio propio, actualizar también `next.config.ts` y las URLs ya guardadas.

### Fintoc

- Webhook: `https://TU-BACKEND.onrender.com/api/v1/webhooks/fintoc`.
- Success: `https://TU-FRONTEND.vercel.app/pago/exitoso`.
- Cancel: `https://TU-FRONTEND.vercel.app/pago/fallido`.

Si no se configura Fintoc, el checkout falla con `fintoc_not_configured`; el
resto de la app funciona.

## 5. Orden de despliegue

1. Crear Neon y probar la URL JDBC.
2. Crear el servicio de Render con las variables.
3. Esperar `/actuator/health` y revisar que Flyway/seed terminen.
4. Crear el proyecto de Vercel y obtener su URL.
5. Actualizar `APP_FRONTEND_URL`, CORS, Google, R2 y Fintoc con las URLs finales.
6. Configurar `NEXT_PUBLIC_API_URL` en Vercel y redeployar.
7. Probar login email, Google, catálogo, subida de imagen, carrito y checkout.

## 6. Checklist para la presentación

- Render free duerme tras 15 minutos; abrir la app 5–10 minutos antes.
- Neon despierta en 0,5–2 segundos; hacer un login de prueba antes de presentar.
- No dejar un ping 24/7 a Neon: consume las 100 CU-horas del plan gratis.
- Render free tiene 512 MB; si hay OOM, usar Render Starter para la demo.
- Tener las cuentas demo del seed a mano.
- Probar la subida de imágenes antes: R2 CORS debe permitir el dominio de Vercel.
- Si no se usa Fintoc en la demo, evitar el checkout.

## 7. Problemas típicos

| Síntoma | Causa | Solución |
|---|---|---|
| `Driver claims to not accept jdbcUrl` | URL sin `jdbc:` | `jdbc:postgresql://...` |
| `Connection attempt failed` | Falta SSL | `?sslmode=require` |
| `password authentication failed` | Credenciales en la URL o mal copiadas | Separar usuario/password |
| Flyway falla | Pooler o esquema existente | Usar URL directa o base nueva |
| Login no persiste | Cookies cross-site | `COOKIE_*_SAME_SITE=None` + `COOKIE_SECURE=true` |
| 401 después del login | CORS/cookies | Revisar origen exacto y `credentials: include` |
| Imagen no sube | CORS de R2 | Permitir `PUT` y `Content-Type` desde Vercel |
| Render unhealthy | Puerto/healthcheck | Revisar `PORT` y `/actuator/health` |

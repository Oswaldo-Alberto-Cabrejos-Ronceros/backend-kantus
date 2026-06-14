# Guía de Despliegue — Kantus Backend

Spring Boot 4 + PostgreSQL + JWT. Imagen Docker lista (multi-stage). Esta guía
asume un proveedor tipo **Render / Railway / Fly.io** (cualquiera que lea el `Dockerfile`).

---

## 1. Variables de entorno

Todos los secretos se leen desde variables de entorno (no hay valores en git).
La app **no arranca** sin las requeridas (las que quedan vacías abajo).

En el repo está `.env.example`. Cópialo a `.env` y rellena los valores:

```bash
cp .env.example .env
```

Contenido (formato `.env`, listo para pegar y completar):

```dotenv
# --- Servidor ---
PORT=8080

# --- Base de datos PostgreSQL (REQUERIDO) ---
DB_HOST=
DB_PORT=5432
DB_NAME=kantus_bd
DB_USER=
DB_PASSWORD=

# --- JWT (REQUERIDO) ---
# Genera uno nuevo:  openssl rand -base64 48
JWT_SECRET=
JWT_EXPIRATION=170000000
JWT_EXPIRATION_REFRESH=170000000

# --- Correo / Gmail (REQUERIDO) ---
# MAIL_PASSWORD = app password de Gmail, NO la contrasena normal.
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=
MAIL_PASSWORD=

# --- WhatsApp Cloud API (REQUERIDO) ---
WHATSAPP_TOKEN=
WHATSAPP_PHONE_ID=
WHATSAPP_VERIFY_TOKEN=
WHATSAPP_APP_SECRET=
WHATSAPP_API_URL=https://graph.facebook.com/v25.0

# --- URL publica del backend ya desplegado, SIN barra final (REQUERIDO) ---
APP_BASE_URL=

# --- CORS: origenes del frontend permitidos (OPCIONAL) ---
# Varias URLs separadas por COMA, sin espacios y sin barra final.
# Si lo dejas vacio se usan los origenes por defecto (localhost + vercel).
APP_CORS_ALLOWED_ORIGINS=https://kantus-front-admin.vercel.app,https://kantus-front-client.vercel.app
```

> En el hosting (Render/Railway) pega estas mismas claves en su panel de
> *Environment Variables*. En **local**, el `.env` o el *Run Configuration*
> de IntelliJ — la app ya no trae secretos embebidos.

---

## 2. Rotar secretos antes de producción ⚠️

Los secretos anteriores estuvieron en git, así que se consideran **comprometidos**.
Genera nuevos:

- **JWT_SECRET**: `openssl rand -base64 48`
- **Gmail**: revoca la app password vieja y crea una nueva en
  *Cuenta de Google → Seguridad → Contraseñas de aplicación*.
- **WhatsApp**: regenera token y app-secret en Meta for Developers.

---

## 3. Usuarios semilla

`DataInitializer` crea usuarios de prueba con contraseña `123456`:

| Email | Rol |
|---|---|
| `admin@gmail.com` | ADMIN |
| `mozo@gmail.com` | MOZO |
| `cajero@gmail.com` | CAJERO |
| `cocina@gmail.com` | COCINERO |
| `repartidor@gmail.com` | DELIVERY |

**En producción cambia estas contraseñas apenas despliegues** (o desactiva el seed).
Son una puerta abierta si quedan con `123456`.

---

## 4. CORS

Los orígenes permitidos se controlan con la variable `APP_CORS_ALLOWED_ORIGINS`
(varias URLs separadas por **coma**, sin espacios y sin barra final).

Si no la defines, se usan los valores por defecto: `localhost:3000/3001` +
los dominios de Vercel (`kantus-front-admin` y `kantus-front-client`).

Para agregar/cambiar dominios del frontend ya **no hace falta tocar código**:
solo edita la variable. Ejemplo:

```dotenv
APP_CORS_ALLOWED_ORIGINS=https://kantus-front-admin.vercel.app,https://kantus-front-client.vercel.app
```

---

## 5. Pasos de despliegue

1. Sube el repo a GitHub (el `.gitignore` ya excluye `target/` y `.claude`).
2. Crea una **base de datos PostgreSQL** en el proveedor; copia sus datos a `DB_*`.
3. Crea un **Web Service** apuntando al repo → detecta el `Dockerfile`.
4. Carga **todas las variables de entorno** de la §1.
5. Deploy. Con la URL final, actualiza `APP_BASE_URL` y vuelve a desplegar.
6. Actualiza el **webhook de WhatsApp** en Meta a
   `https://<tu-backend>/api/whatsapp/webhook`.
7. Verifica: abre `https://<tu-backend>/swagger-ui.html` y haz login.

---

## 6. Notas

- **`spring.jpa.hibernate.ddl-auto=update`**: Hibernate ajusta el esquema solo.
  Sirve para este proyecto; evita borrar columnas en las entidades sin pensarlo.
- El **Dockerfile** es multi-stage y usa `${PORT}`. No requiere cambios.
- Swagger queda público (`/swagger-ui.html`, `/v3/api-docs/**`); si no lo quieres
  expuesto en prod, pon `springdoc.api-docs.enabled=false`.

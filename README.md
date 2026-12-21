# TechService - Backend

Backend API de **TechService** construido con **Java 21 + Spring Boot 3**, seguridad con **Spring Security + JWT** y persistencia en **PostgreSQL** (compatible con Neon).

## 1) Resumen de lo detectado en el frontend

Se analizó el frontend en `../frontend` (React + Vite, sin router, una sola vista en `App.jsx`).

- **Página principal:** `App.jsx` compone la landing de TechService con navegación, portada, servicios, portafolio, contacto y pie de página.
- **Conexión con el backend:** el formulario de contacto envía una solicitud con `POST /api/public/solicitudes` y muestra el código de seguimiento que devuelve la API.
- **Formularios detectados:**
  - `ContactSection.jsx` tiene un formulario de cotización con campos: `name`, `equipment` (PC de Escritorio / Laptop / Notebook), `service`, `details`.
  - Tras registrar la solicitud, permite continuar la conversación por WhatsApp; si falla la API, muestra el error y ofrece WhatsApp como alternativa.
- **Datos estáticos:** servicios, portafolio y configuración de contacto están en `frontend/src/data/servicesData.js`.
- **Administración:** `/admin` autentica con JWT y permite a los administradores consultar todas las solicitudes. El access token queda en memoria y el refresh token se mantiene en cookie HttpOnly.

El backend mantiene `GET /api/test` como endpoint de comprobación y expone la base segura (auth JWT, roles y endpoints públicos/protegidos).

## 2) Endpoints

### Públicos
- `GET /api/health` — Health check.
- `GET /api/test` — Compatibilidad con el frontend actual. Respuesta: `{ "message": "..." }`.
- `POST /api/auth/login` — Login con email/password. Devuelve access token y setea refresh token en cookie `HttpOnly`.
- `POST /api/auth/refresh` — Renueva access token usando la cookie de refresh (rotación de refresh token).
- `POST /api/auth/logout` — Revoca refresh token y limpia cookie.
- `POST /api/public/solicitudes` — Crea una solicitud pública de servicio (cotización/ingreso).
- `GET /api/public/solicitudes/{trackingCode}` — Consulta pública de seguimiento por código.

### Protegidos (JWT Bearer)
- `GET /api/users/me` — Perfil del usuario autenticado.
- `GET /api/solicitudes` — Lista solicitudes (panel interno).
- `GET /api/solicitudes/{id}` — Detalle de solicitud.
- `PATCH /api/solicitudes/{id}/status` — Actualiza estado/notas internas.

### Roles
- `ADMIN`
- `TECNICO`

Todas las rutas del panel interno (`/api/solicitudes/**`, `/api/users/me`) requieren JWT válido. `/api/admin/**` queda reservado para rol `ADMIN`.
La lista completa de `GET /api/solicitudes` está restringida al rol `ADMIN`.

## 3) Contratos principales

### Login
`POST /api/auth/login`
```json
{
  "email": "admin@techservice.cl",
  "password": "<contraseña configurada en ADMIN_PASSWORD>"
}
```
Respuesta:
```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "name": "Administrador TechService",
    "email": "admin@techservice.cl",
    "role": "ADMIN"
  }
}
```
Además setea cookie `refresh_token` (`HttpOnly`, `SameSite` configurable, `Secure` configurable).

### Refresh
`POST /api/auth/refresh` (sin body, usa cookie)
```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

### Solicitud pública
`POST /api/public/solicitudes`
```json
{
  "name": "Juan Pérez",
  "email": "juan@mail.com",
  "phone": "+56912345678",
  "equipmentType": "Laptop / Notebook",
  "serviceType": "Mantenimiento",
  "details": "El equipo se calienta y hace ruido."
}
```

## 4) Seguridad implementada

- Access Token JWT de corta duración (15 min por defecto).
- Refresh Token de larga duración (7 días por defecto) en cookie `HttpOnly`.
- Cookie con `Secure` configurable por entorno (`APP_COOKIE_SECURE`) y `SameSite` configurable (`APP_COOKIE_SAME_SITE`).
- Filtro JWT (`OncePerRequestFilter`) para rutas protegidas.
- Contraseñas hasheadas con `BCryptPasswordEncoder`.
- CORS estricto con `allowCredentials=true` para:
  - `http://localhost:5173`
  - `https://tech-service-iota.vercel.app`
- Manejo global de errores con `@RestControllerAdvice` (sin stack traces ni detalles internos).

## 5) Variables de entorno

Revisa `.env.example`. Variables principales:

- `PORT`
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET`, `JWT_ACCESS_EXPIRATION_MS`, `JWT_REFRESH_EXPIRATION_MS`
- `CORS_ALLOWED_ORIGINS`, `FRONTEND_URL`
- `APP_COOKIE_SECURE`, `APP_COOKIE_SAME_SITE`
- `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` (bootstrap del primer admin)

Define `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `ADMIN_PASSWORD` en el entorno antes de iniciar la API. `JWT_SECRET` debe tener al menos 32 bytes y `ADMIN_PASSWORD` solo se requiere cuando el bootstrap va a crear el primer administrador. El bootstrap no reemplaza la contraseña de un administrador que ya existe en la base de datos. No guardes los valores reales en el repositorio.

## 6) Levantar en local (Linux/macOS)

### Requisitos
- Java 21
- Maven wrapper incluido (`./mvnw`)
- PostgreSQL (local o Neon)

### Pasos
```bash
cd backend

# 1) Exporta variables de entorno (ejemplo)
export DB_URL="jdbc:postgresql://localhost:5432/techservice"
export DB_USERNAME="<usuario PostgreSQL>"
export DB_PASSWORD="<contraseña PostgreSQL>"
export JWT_SECRET="<secreto aleatorio de al menos 32 bytes>"
export ADMIN_EMAIL="admin@techservice.cl"
export ADMIN_PASSWORD="<contraseña segura para el primer administrador>"
export APP_COOKIE_SECURE="false"
export CORS_ALLOWED_ORIGINS="http://localhost:5173,https://tech-service-iota.vercel.app"

# 2) Levantar API
./mvnw spring-boot:run
```

La API quedará en `http://localhost:8080`.

### Comprobar la API
```bash
curl http://localhost:8080/api/test
```
Respuesta esperada:
```json
{"message":"TechService API conectada correctamente"}
```

## 7) Configurar la URL base del API en el frontend

El frontend toma la URL base desde `VITE_API_BASE_URL`. Para desarrollo local, el valor por defecto es `http://localhost:8080`; también está documentado en `frontend/.env.example`.

Para apuntar a un backend desplegado, configura `VITE_API_BASE_URL` en el entorno de compilación del frontend (por ejemplo, las variables de entorno de Vercel) con el origen real de la API, sin `/api` al final. El origen público del frontend también debe estar incluido en `CORS_ALLOWED_ORIGINS` del backend.

## 8) Nota sobre el frontend actual

El catálogo y el portafolio de la landing son estáticos. Las solicitudes de cotización se guardan mediante el backend y se consultan desde `/admin`; la API y PostgreSQL deben estar disponibles. La ruta administrativa exige una cuenta con rol `ADMIN`.

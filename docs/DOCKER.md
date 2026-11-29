# DOCKER.md — Despliegue local de BiblioTech con contenedores

## Requisitos previos
- Docker Desktop en estado *running* (Windows: virtualización activa y `hypervisorlaunchtype auto`).
- Copiar `.env.example` como `.env` y completar `DB_PASSWORD`. El `.env` está en `.gitignore`.

## Estructura de contenedores

| Servicio | Imagen | Puerto interno | Publicado | Función |
|---|---|---|---|---|
| `db` | `postgres:17` | 5432 | — (solo red interna) | Base de datos; `init.sql` crea el esquema y datos de ejemplo; healthcheck `pg_isready` |
| `backend` | `./backend` (multi-stage JDK 21 → JRE 21) | 8080 | 8080 | API Spring Boot; se conecta a `jdbc:postgresql://db:5432/...` |
| `frontend` | `./frontend` (multi-stage Node 22 → Nginx) | 80 | 4200 | Sirve Angular y reenvía `/api/` a `http://backend:8080` |
| `proxy` (release) | `nginx:1.29-alpine` | 443 / 80 | 443 / 80 | HTTPS con certificado local; redirige HTTP→HTTPS |

Regla de oro: **dentro** de Docker se usa el nombre del servicio (`db`, `backend`); **fuera**, `localhost` y el puerto publicado.

## Dockerfiles multi-stage
- **backend/Dockerfile**: la etapa `build` usa `eclipse-temurin:21-jdk` y Maven Wrapper (`sed` corrige saltos de línea CRLF de Windows), descarga dependencias en una capa propia (caché) y empaqueta con `-DskipTests` (las pruebas se ejecutan en el CI). La etapa final copia solo el JAR a `eclipse-temurin:21-jre` y ejecuta con un usuario sin privilegios.
- **frontend/Dockerfile**: `node:22-alpine` ejecuta `npm ci` y `npm run build`; la imagen final `nginx` solo contiene `dist/frontend/browser` y `nginx.conf`.

## Variables (.env)

| Variable | Uso |
|---|---|
| `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Credenciales de PostgreSQL y del datasource de Spring |
| `SPRING_PROFILE` | `dev` (ddl-auto=update, datos de ejemplo) o `prod` (ddl-auto=validate) |
| `GH_USER`, `VERSION` | Imagen a descargar de GHCR en `docker-compose.release.yml` |

## Comandos

| Comando | Función |
|---|---|
| `docker compose config` | Valida el YAML y muestra las variables resueltas |
| `docker compose up -d --build` | Construye las imágenes y levanta los 3 servicios |
| `docker compose ps` | Estado de los servicios (db *healthy*) |
| `docker compose logs -f backend` | Logs del backend |
| `curl http://localhost:4200/api/libros` | Comprueba Nginx → backend → PostgreSQL |
| `docker compose down` | Detiene y elimina contenedores (conserva el volumen) |
| `docker compose down -v` | También borra la base de datos (volumen) |
| `docker compose -f docker-compose.release.yml pull && ... up -d` | Despliega desde GHCR (sin compilar) |

## Problemas encontrados y solución

| Problema | Causa | Solución |
|---|---|---|
| Docker Desktop se cerraba con *"initializing Inference manager… dockerInference"* | Hipervisor de Windows desactivado (`HypervisorPresent=False`, WSL: `HCS_E_HYPERV_NOT_INSTALLED`) y un socket huérfano | `bcdedit /set hypervisorlaunchtype auto`, habilitar *VirtualMachinePlatform* y WSL, reiniciar y borrar `%LOCALAPPDATA%\Docker\run\dockerInference` |
| `npm install` no instalaba `@angular/build` | `NODE_ENV=production` en el sistema omite devDependencies | `npm install --include=dev` |
| El backend no conectaba a la BD con `localhost` | Dentro del contenedor `localhost` es el propio backend | URL `jdbc:postgresql://db:5432/...` |

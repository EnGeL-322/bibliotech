# Estrategia de entrega de BiblioTech

## Decisión: **Blue-green** (con canary como mejora futura)

BiblioTech lo usan cientos de estudiantes en horarios pico (inicio de ciclo, lunes 8:00 a. m.). Un error en el flujo de préstamos bloquea a todos. Por eso se elige **blue-green**:

- Se mantienen dos versiones del frontend/backend: **blue** (estable, p. ej. 1.0.0) y **green** (nueva, 1.0.1), ambas descargadas de GHCR.
- El proxy Nginx envía el 100 % del tráfico a blue. Se verifica green (prueba de humo: `GET /api/libros`, préstamo de prueba, Newman).
- Se cambia una línea en `proxy/nginx.conf` (`proxy_pass http://frontend-green:80;`) y `nginx -s reload`: el cambio es instantáneo y sin compilar.

**Por qué no rolling:** con una sola máquina y Docker Compose no hay varias réplicas que actualizar de a poco; `docker compose up -d` recrea el contenedor y hay una breve interrupción (actualización convencional).
**Por qué no canary (todavía):** exige métricas por versión y reparto por porcentaje (`split_clients`), más complejo de operar para el equipo. Es la evolución natural cuando haya monitoreo.

## Rollback
1. **Blue-green:** volver a `proxy_pass http://frontend-blue:80;` y `docker compose -f docker-compose.release.yml exec proxy nginx -s reload` (segundos).
2. **Por versión (compose release):** en `.env` cambiar `VERSION=1.0.1` → `VERSION=1.0.0` y ejecutar
   `docker compose -f docker-compose.release.yml up -d`. La imagen 1.0.0 sigue publicada en GHCR, por eso el regreso es inmediato.
3. Base de datos: los cambios de esquema se hacen compatibles hacia atrás (expand/contract) para que la versión anterior siga funcionando.

## Secretos y perfiles
- Contraseñas solo en `.env` local (ignorado por Git) y en **GitHub Secrets** (`DB_PASSWORD`, `SONAR_TOKEN`). El pipeline usa `secrets.GITHUB_TOKEN` (temporal) para GHCR.
- Perfiles de Spring: `dev` (H2 o PostgreSQL, `ddl-auto=update`, datos de ejemplo) y `prod` (solo PostgreSQL, `ddl-auto=validate`, logs WARN, sin trazas al cliente). Se elige con `SPRING_PROFILES_ACTIVE`.

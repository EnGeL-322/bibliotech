# BiblioTech

Sistema de préstamos de biblioteca desarrollado para el curso **Pruebas y Despliegue del Software** (UPeU — E.P. Ingeniería de Sistemas).
Autor: **Ramiro Vargas Tupac**

| Capa | Tecnología |
|---|---|
| Backend | Java 21 · Spring Boot 3.5 · Spring Data JPA · PostgreSQL 17 (H2 para pruebas) |
| Frontend | Angular 20 (2 pantallas: `/libros` y `/prestamos`) servido por Nginx |
| Pruebas | JUnit 5 · Mockito · @WebMvcTest/MockMvc · @SpringBootTest · JaCoCo · Jasmine/Karma · Cypress · Postman/Newman · JMeter |
| CI/CD | GitHub Actions (`ci.yml`, `cd.yml`) · SonarCloud · Docker multi-stage · Docker Compose · GHCR |

## Reglas de negocio

| Código | Función | Reglas |
|---|---|---|
| RN-01 | Registrar libro | ISBN obligatorio y único; título y autor obligatorios; ejemplares ≥ 0; estado calculado (DISPONIBLE / NO DISPONIBLE) |
| RN-02 | Registrar estudiante | DNI obligatorio (8 dígitos) y único; nombre obligatorio; estado inicial ACTIVO |
| RN-03 | Registrar préstamo | El libro debe existir; ejemplares > 0; estudiante ACTIVO; máximo 3 préstamos activos. Baja un ejemplar |
| RN-04 | Devolver libro | El préstamo debe existir y estar ACTIVO; sube un ejemplar y pasa a DEVUELTO |

## API

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/libros` | 200 lista con estado |
| GET | `/api/libros/{id}` | 200 / 404 |
| POST | `/api/libros` | 201 / 400 |
| GET, POST | `/api/estudiantes` | 200 / 201 / 400 |
| GET | `/api/prestamos` | 200 |
| POST | `/api/prestamos` | 201 / 400 / 404 |
| PUT | `/api/prestamos/{id}/devolucion` | 200 / 400 / 404 |

## Entorno y comandos

Requisitos: JDK 21, Node 22, Docker Desktop. (En Windows, si `NODE_ENV=production` está definido, instalar con `npm install --include=dev`).

```bash
# Backend: pruebas unitarias, Mockito, integración y JaCoCo (umbral 80 %)
cd backend && ./mvnw test        # pruebas
cd backend && ./mvnw verify      # + reporte backend/target/site/jacoco/index.html y control de cobertura

# Frontend
cd frontend && npm ci && npx ng test --watch=false --code-coverage
cd frontend && npm start         # http://localhost:4200 (proxy /api -> :8080)

# Sistema completo con Docker (backend + frontend + PostgreSQL)
cp .env.example .env             # completar DB_PASSWORD
docker compose up -d --build
docker compose ps

# API y E2E (con el sistema levantado)
cd postman && npx newman run coleccion.json -e entorno-local.json
cd e2e && npm ci && npx cypress run

# Despliegue desde GHCR con HTTPS local
docker compose -f docker-compose.release.yml pull
docker compose -f docker-compose.release.yml up -d   # https://localhost
```

## Estructura

```
bibliotech/
├── .github/workflows/   ci.yml · cd.yml · demo-secreto.yml
├── backend/             Spring Boot (controller, service, repository, model) + Dockerfile
│   └── src/test/java/…  unitarias/ · mockito/ · integracion/
├── frontend/            Angular (libros/, prestamos/ + *.spec.ts) + Dockerfile + nginx.conf
├── e2e/                 Cypress (3 flujos)
├── postman/             colección y entorno (Newman)
├── performance/         plan JMeter
├── database/init.sql    esquema para el perfil prod
├── proxy/nginx.conf     HTTPS (443) delante del frontend
├── docs/                informes, grafos, política de ramas, evidencias
├── docker-compose.yml · docker-compose.release.yml · .env.example
```

Documentación: [Política de ramas](docs/politica-de-ramas.md) · [Docker](docs/DOCKER.md) · [Estrategia de entrega](docs/estrategia-de-entrega.md)

# Política de ramas y revisión (Git Flow)

| Rama | Propósito | Reglas |
|---|---|---|
| `main` | Versión estable y desplegable. Cada versión lleva etiqueta `vX.Y.Z`. | Protegida: no se hace push directo; solo entra por Pull Request desde `develop` con CI en verde. |
| `develop` | Integración de funcionalidades terminadas. | Solo recibe Pull Requests desde `feature/*`. CI obligatorio. |
| `feature/<nombre>` | Una funcionalidad o cambio. Se crea desde `develop`. | Commits pequeños y descriptivos. Se elimina después del merge. |

## Flujo
1. `git switch develop && git pull` → `git switch -c feature/<nombre>`
2. Commits → `git push -u origin feature/<nombre>`
3. Pull Request hacia `develop`. GitHub Actions ejecuta `ci.yml`.
4. Revisión: un compañero (o el autor, en el trabajo individual) revisa con la lista de abajo y deja comentarios.
5. Merge solo con todos los jobs en verde. Para publicar: PR `develop → main` y etiqueta `vX.Y.Z` (dispara `cd.yml`).

## Criterios para aprobar un Pull Request
- [ ] Los jobs `backend`, `frontend` y `e2e` del CI están en verde.
- [ ] La cobertura JaCoCo se mantiene ≥ 80 % y el quality gate de SonarCloud aprueba.
- [ ] Cada regla nueva o cambiada tiene al menos una prueba válida y una inválida.
- [ ] No hay contraseñas, tokens ni `.env` en el diff (solo `.env.example`).
- [ ] Nombres de pruebas y commits descriptivos; sin código comentado ni `System.out`.

## Versionado semántico
`MAYOR.MENOR.PARCHE`: `1.0.0` primera entrega; `1.0.1` corrección o cambio visible menor; `1.1.0` funcionalidad nueva compatible; `2.0.0` cambio incompatible de la API.

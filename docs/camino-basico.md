# Método del camino básico — BiblioTech

Casos de prueba completos: [casos-de-prueba-BiblioTech.xlsx](casos-de-prueba-BiblioTech.xlsx) · Pruebas: `backend/src/test/java/pe/edu/upeu/bibliotech/unitarias/PrestamoCaminoBasicoTest.java`

## registrarPrestamo() — RN-03

![Grafo de registrarPrestamo](grafo-registrarPrestamo.png)

Decisiones: D1 ¿el libro existe?, D2 ¿tiene ejemplares?, D3 ¿el estudiante está ACTIVO?, D4 ¿tiene menos de 3 préstamos activos?

**V(G) = 4 + 1 = 5** · comprobación: E − N + 2 = 14 − 11 + 2 = 5

| Camino | Nodos | Caso | Esperado | Prueba |
|---|---|---|---|---|
| C1 | 1-2-3-11 | libro inexistente | 404 "El libro no existe" | `c1_libroNoExiste` |
| C2 | 1-2-4-5-11 | 0 ejemplares | 400 "No hay ejemplares disponibles" | `c2_sinEjemplares` |
| C3 | 1-2-4-6-7-11 | estudiante INACTIVO | 400 "El estudiante no esta activo" | `c3_estudianteInactivo` |
| C4 | 1-2-4-6-8-9-11 | 3 préstamos activos (borde) | 400 "ya tiene 3 prestamos activos" | `c4_maximoPrestamos` |
| C5 | 1-2-4-6-8-10-11 | 2 préstamos activos (borde) | préstamo ACTIVO, stock − 1 | `c5_prestamoAutorizado` |

## devolverLibro() — RN-04

![Grafo de devolverLibro](grafo-devolverLibro.png)

Decisiones: D1 ¿el préstamo existe?, D2 ¿está ACTIVO? → **V(G) = 3** · E − N + 2 = 8 − 7 + 2 = 3

| Camino | Nodos | Caso | Esperado | Prueba |
|---|---|---|---|---|
| D-C1 | 1-2-3-7 | préstamo inexistente | 404 | `d1_prestamoNoExiste` |
| D-C2 | 1-2-4-5-7 | préstamo DEVUELTO | 400 "El prestamo ya fue devuelto" | `d2_prestamoYaDevuelto` |
| D-C3 | 1-2-4-6-7 | préstamo ACTIVO | DEVUELTO, stock + 1 | `d3_devolucionCorrecta` |

## Pirámide de pruebas

![Pirámide](piramide-de-pruebas.png)

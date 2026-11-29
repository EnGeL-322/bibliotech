// Flujo 3: el sistema rechaza el prestamo y muestra el mensaje de la regla RN-03
describe('Flujo 3 - Prestamo rechazado', () => {
  it('rechaza el prestamo de un libro sin ejemplares', () => {
    const titulo = `Libro agotado E2E ${Date.now()}`;
    const dni = `${Date.now() + 7}`.slice(-8);
    const nombre = `Estudiante agotado ${dni}`;
    cy.request('POST', '/api/libros', { isbn: `A${Date.now()}`, titulo, autor: 'Cypress', ejemplaresDisponibles: 0 });
    cy.request('POST', '/api/estudiantes', { nombre, dni });

    cy.visit('/prestamos');
    cy.get('[data-cy=estudiante]').select(`${nombre} (ACTIVO)`);
    cy.get('[data-cy=libro]').select(`${titulo} - 0 ejemplar(es)`);
    cy.get('[data-cy=btn-prestar]').click();

    cy.get('[data-cy=mensaje]').should('have.class', 'mal').and('contain', 'No hay ejemplares disponibles');
  });

  it('rechaza la devolucion de un prestamo inexistente desde la API (404)', () => {
    cy.request({ method: 'PUT', url: '/api/prestamos/999999/devolucion', failOnStatusCode: false })
      .its('status').should('eq', 404);
  });
});

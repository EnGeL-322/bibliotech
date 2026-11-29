// Flujo 2: registrar un prestamo y devolverlo (Pantalla 2, RN-03 y RN-04)
describe('Flujo 2 - Prestamo exitoso y devolucion', () => {
  it('presta un libro con stock a un estudiante ACTIVO y luego lo devuelve', () => {
    const titulo = `Libro E2E prestamo ${Date.now()}`;
    const isbn = `${Date.now()}`;
    const dni = `${Date.now()}`.slice(-8);
    const nombre = `Estudiante E2E ${dni}`;

    cy.request('POST', '/api/libros', { isbn, titulo, autor: 'Cypress', ejemplaresDisponibles: 1 });
    cy.request('POST', '/api/estudiantes', { nombre, dni });

    cy.visit('/prestamos');
    cy.get('[data-cy=estudiante]').select(`${nombre} (ACTIVO)`);
    cy.get('[data-cy=libro]').select(`${titulo} - 1 ejemplar(es)`);
    cy.get('[data-cy=btn-prestar]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'registrado');
    cy.contains('[data-cy=fila-prestamo]', titulo).should('contain', 'ACTIVO');
    cy.get('[data-cy=libro]').find('option').contains(`${titulo} - 0 ejemplar(es)`);

    cy.contains('[data-cy=fila-prestamo]', titulo).find('[data-cy=btn-devolver]').click();
    cy.get('[data-cy=mensaje]').should('contain', 'devuelto');
    cy.contains('[data-cy=fila-prestamo]', titulo).should('contain', 'DEVUELTO');
  });
});

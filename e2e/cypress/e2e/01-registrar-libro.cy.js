// Flujo 1: registrar un libro y verlo en el catalogo (Pantalla 1, RN-01)
describe('Flujo 1 - Catalogo de libros', () => {
  it('registra un libro y aparece en la lista como DISPONIBLE', () => {
    const isbn = `978${Date.now()}`.slice(0, 13);
    const titulo = `Pruebas de Software E2E ${Date.now()}`;

    cy.visit('/libros');
    cy.get('[data-cy=isbn]').type(isbn);
    cy.get('[data-cy=titulo-libro]').type(titulo);
    cy.get('[data-cy=autor]').type('Glenford Myers');
    cy.get('[data-cy=ejemplares]').clear().type('2');
    cy.get('[data-cy=btn-registrar]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'registrado');
    cy.contains('[data-cy=fila-libro]', titulo).should('contain', isbn).and('contain', 'DISPONIBLE');
  });

  it('muestra los errores de validacion si faltan datos o hay ejemplares negativos', () => {
    cy.visit('/libros');
    cy.get('[data-cy=ejemplares]').clear().type('-3');
    cy.get('[data-cy=btn-registrar]').click();
    cy.get('[data-cy=error-isbn]').should('be.visible');
    cy.get('[data-cy=error-titulo]').should('be.visible');
    cy.get('[data-cy=error-ejemplares]').should('be.visible');
  });
});

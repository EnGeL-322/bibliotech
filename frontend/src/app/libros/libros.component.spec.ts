import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { LibrosComponent } from './libros.component';
import { LibroService } from './libro.service';

describe('LibrosComponent', () => {
  let fixture: ComponentFixture<LibrosComponent>;
  let component: LibrosComponent;
  let servicio: jasmine.SpyObj<LibroService>;

  beforeEach(async () => {
    servicio = jasmine.createSpyObj<LibroService>('LibroService', ['listar', 'registrar']);
    servicio.listar.and.returnValue(of([
      { id: 1, isbn: '111', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' },
      { id: 2, isbn: '222', titulo: 'Design Patterns', autor: 'Gamma', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' },
    ]));
    await TestBed.configureTestingModule({
      imports: [LibrosComponent],
      providers: [{ provide: LibroService, useValue: servicio }],
    }).compileComponents();
    fixture = TestBed.createComponent(LibrosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('lista los libros que devuelve el backend', () => {
    const filas = fixture.nativeElement.querySelectorAll('[data-cy="fila-libro"]');
    expect(filas.length).toBe(2);
    expect(filas[1].textContent).toContain('NO DISPONIBLE');
  });

  it('el ISBN es obligatorio', () => {
    const isbn = component.form.controls.isbn;
    isbn.setValue('');
    isbn.markAsTouched();
    fixture.detectChanges();
    expect(isbn.hasError('required')).toBeTrue();
    expect(fixture.nativeElement.querySelector('[data-cy="error-isbn"]')).not.toBeNull();
  });

  it('los ejemplares no pueden ser negativos', () => {
    const ej = component.form.controls.ejemplaresDisponibles;
    ej.setValue(-1);
    expect(ej.hasError('min')).toBeTrue();
    ej.setValue(0);
    expect(ej.valid).toBeTrue();
  });

  it('no llama al servicio si el formulario es invalido', () => {
    component.registrar();
    expect(servicio.registrar).not.toHaveBeenCalled();
  });

  it('registra un libro valido y muestra el mensaje', () => {
    servicio.registrar.and.returnValue(of({ id: 3, isbn: '333', titulo: 'Refactoring', autor: 'Fowler', ejemplaresDisponibles: 1 }));
    component.form.setValue({ isbn: '333', titulo: 'Refactoring', autor: 'Fowler', ejemplaresDisponibles: 1 });
    component.registrar();
    fixture.detectChanges();
    expect(servicio.registrar).toHaveBeenCalled();
    expect(fixture.nativeElement.querySelector('[data-cy="mensaje"]').textContent).toContain('Refactoring');
  });

  it('muestra el mensaje de error del backend (ISBN duplicado)', () => {
    servicio.registrar.and.returnValue(throwError(() => ({ status: 400, error: { mensaje: 'Ya existe un libro con ese ISBN' } })));
    component.form.setValue({ isbn: '111', titulo: 'X', autor: 'Y', ejemplaresDisponibles: 1 });
    component.registrar();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('[data-cy="mensaje"]').textContent).toContain('Ya existe un libro con ese ISBN');
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { PrestamosComponent } from './prestamos.component';
import { PrestamoService } from './prestamo.service';
import { LibroService } from '../libros/libro.service';
import { Prestamo } from '../models';

describe('PrestamosComponent', () => {
  let fixture: ComponentFixture<PrestamosComponent>;
  let component: PrestamosComponent;
  let prestamos: jasmine.SpyObj<PrestamoService>;

  const prestamo: Prestamo = {
    id: 4, fechaPrestamo: '2026-11-28', estado: 'ACTIVO',
    estudiante: { id: 1, nombre: 'Ana', dni: '70112233', estado: 'ACTIVO' },
    libro: { id: 1, isbn: '1', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 1 },
  };

  beforeEach(async () => {
    prestamos = jasmine.createSpyObj<PrestamoService>('PrestamoService', ['listar', 'estudiantes', 'registrar', 'devolver', 'activosDe']);
    prestamos.listar.and.returnValue(of([prestamo]));
    prestamos.estudiantes.and.returnValue(of([prestamo.estudiante]));
    const libros = jasmine.createSpyObj<LibroService>('LibroService', ['listar']);
    libros.listar.and.returnValue(of([prestamo.libro]));

    await TestBed.configureTestingModule({
      imports: [PrestamosComponent],
      providers: [
        { provide: PrestamoService, useValue: prestamos },
        { provide: LibroService, useValue: libros },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(PrestamosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('pide seleccionar estudiante y libro', () => {
    component.registrar();
    expect(component.mensaje()?.texto).toBe('Seleccione un estudiante y un libro');
    expect(prestamos.registrar).not.toHaveBeenCalled();
  });

  it('muestra el rechazo del backend (RN-03)', () => {
    prestamos.registrar.and.returnValue(throwError(() => ({ error: { mensaje: 'El estudiante no esta activo' } })));
    component.form.setValue({ estudianteId: 1, libroId: 1 });
    component.registrar();
    expect(component.mensaje()).toEqual({ tipo: 'mal', texto: 'El estudiante no esta activo' });
  });

  it('registra el prestamo y recarga la lista', () => {
    prestamos.registrar.and.returnValue(of(prestamo));
    component.form.setValue({ estudianteId: 1, libroId: 1 });
    component.registrar();
    expect(component.mensaje()?.tipo).toBe('ok');
    expect(prestamos.listar).toHaveBeenCalledTimes(2);
  });

  it('devuelve un prestamo activo (RN-04)', () => {
    prestamos.devolver.and.returnValue(of({ ...prestamo, estado: 'DEVUELTO' }));
    fixture.nativeElement.querySelector('[data-cy="btn-devolver"]').click();
    expect(prestamos.devolver).toHaveBeenCalledWith(4);
    expect(component.mensaje()?.texto).toContain('devuelto');
  });

  it('muestra error si la devolucion falla', () => {
    prestamos.devolver.and.returnValue(throwError(() => ({ error: { mensaje: 'El prestamo ya fue devuelto' } })));
    component.devolver(prestamo);
    expect(component.mensaje()?.texto).toBe('El prestamo ya fue devuelto');
  });

  it('Practica 08: muestra los prestamos activos del estudiante', () => {
    prestamos.activosDe.and.returnValue(of([prestamo]));
    component.verActivos(1);
    fixture.detectChanges();
    expect(prestamos.activosDe).toHaveBeenCalledWith(1);
    expect(fixture.nativeElement.querySelectorAll('[data-cy="activo"]').length).toBe(1);
  });

  it('Practica 08: pide seleccionar estudiante para consultar', () => {
    component.verActivos(null);
    expect(component.mensaje()?.texto).toBe('Seleccione un estudiante para consultar');
    expect(prestamos.activosDe).not.toHaveBeenCalled();
  });
});

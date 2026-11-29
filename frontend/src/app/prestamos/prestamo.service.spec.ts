import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamoService } from './prestamo.service';

describe('PrestamoService (HttpTestingController)', () => {
  let service: PrestamoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PrestamoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('POST /api/prestamos envia estudiante y libro', () => {
    service.registrar(1, 2).subscribe();
    const req = http.expectOne('/api/prestamos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ estudianteId: 1, libroId: 2 });
    req.flush({});
  });

  it('PUT /api/prestamos/{id}/devolucion', () => {
    service.devolver(5).subscribe();
    const req = http.expectOne('/api/prestamos/5/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('propaga el error 400 con el mensaje de la regla RN-03', () => {
    let mensaje = '';
    service.registrar(1, 9).subscribe({ error: (e) => (mensaje = e.error.mensaje) });
    http.expectOne('/api/prestamos').flush({ mensaje: 'No hay ejemplares disponibles' }, { status: 400, statusText: 'Bad Request' });
    expect(mensaje).toBe('No hay ejemplares disponibles');
  });

  it('GET de prestamos y estudiantes', () => {
    service.listar().subscribe();
    service.estudiantes().subscribe();
    http.expectOne('/api/prestamos').flush([]);
    http.expectOne('/api/estudiantes').flush([]);
    expect(true).toBeTrue();
  });

  it('Practica 08: GET /api/prestamos/estudiante/{id}/activos', () => {
    let n = -1;
    service.activosDe(3).subscribe((l) => (n = l.length));
    const req = http.expectOne('/api/prestamos/estudiante/3/activos');
    expect(req.request.method).toBe('GET');
    req.flush([]);
    expect(n).toBe(0);
  });
});

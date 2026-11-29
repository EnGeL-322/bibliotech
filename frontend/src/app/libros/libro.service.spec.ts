import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';
import { Libro } from '../models';

describe('LibroService (HttpTestingController)', () => {
  let service: LibroService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(LibroService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('GET /api/libros devuelve la lista', () => {
    const datos: Libro[] = [{ id: 1, isbn: '1', titulo: 'Clean Code', autor: 'Martin', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' }];
    let recibido: Libro[] = [];
    service.listar().subscribe((l) => (recibido = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('GET');
    req.flush(datos);
    expect(recibido.length).toBe(1);
    expect(recibido[0].titulo).toBe('Clean Code');
  });

  it('POST /api/libros envia el libro en el cuerpo', () => {
    const nuevo: Libro = { isbn: '978', titulo: 'T', autor: 'A', ejemplaresDisponibles: 1 };
    let creado: Libro | undefined;
    service.registrar(nuevo).subscribe((l) => (creado = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush({ ...nuevo, id: 7, estado: 'DISPONIBLE' }, { status: 201, statusText: 'Created' });
    expect(creado?.id).toBe(7);
  });
});

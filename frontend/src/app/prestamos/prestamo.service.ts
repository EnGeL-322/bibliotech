import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Estudiante, Prestamo } from '../models';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>('/api/prestamos');
  }

  estudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>('/api/estudiantes');
  }

  /** Practica 08: prestamos ACTIVOS de un estudiante. */
  activosDe(estudianteId: number): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`/api/prestamos/estudiante/${estudianteId}/activos`);
  }

  registrar(estudianteId: number, libroId: number): Observable<Prestamo> {
    return this.http.post<Prestamo>('/api/prestamos', { estudianteId, libroId });
  }

  devolver(prestamoId: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`/api/prestamos/${prestamoId}/devolucion`, {});
  }
}

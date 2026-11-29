import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Estudiante, Libro, Prestamo, mensajeDeError } from '../models';
import { LibroService } from '../libros/libro.service';
import { PrestamoService } from './prestamo.service';

/** Pantalla 2 - Registrar prestamo y devolver libro (RN-03 y RN-04). */
@Component({
  selector: 'app-prestamos',
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.component.html',
})
export class PrestamosComponent implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  readonly estudiantes = signal<Estudiante[]>([]);
  readonly libros = signal<Libro[]>([]);
  readonly prestamos = signal<Prestamo[]>([]);
  readonly activos = signal<Prestamo[] | null>(null);
  readonly estudianteConsulta = signal<number | null>(null);
  readonly mensaje = signal<{ tipo: 'ok' | 'mal'; texto: string } | null>(null);

  readonly form = this.fb.group({
    estudianteId: [null as number | null, Validators.required],
    libroId: [null as number | null, Validators.required],
  });

  ngOnInit(): void {
    this.prestamoService.estudiantes().subscribe((e) => this.estudiantes.set(e));
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe((l) => this.libros.set(l));
    this.prestamoService.listar().subscribe((p) => this.prestamos.set(p));
  }

  registrar(): void {
    const { estudianteId, libroId } = this.form.getRawValue();
    if (this.form.invalid || estudianteId == null || libroId == null) {
      this.mensaje.set({ tipo: 'mal', texto: 'Seleccione un estudiante y un libro' });
      return;
    }
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: (p) => {
        this.mensaje.set({ tipo: 'ok', texto: `Prestamo #${p.id} registrado: "${p.libro.titulo}"` });
        this.cargar();
      },
      error: (err) => this.mensaje.set({ tipo: 'mal', texto: mensajeDeError(err) }),
    });
  }

  /** Practica 08: consulta de prestamos activos de un estudiante. */
  verActivos(estudianteId: number | null): void {
    if (estudianteId == null) {
      this.mensaje.set({ tipo: 'mal', texto: 'Seleccione un estudiante para consultar' });
      return;
    }
    this.prestamoService.activosDe(Number(estudianteId)).subscribe({
      next: (lista) => this.activos.set(lista),
      error: (err) => {
        this.activos.set(null);
        this.mensaje.set({ tipo: 'mal', texto: mensajeDeError(err) });
      },
    });
  }

  devolver(prestamo: Prestamo): void {
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: () => {
        this.mensaje.set({ tipo: 'ok', texto: `Prestamo #${prestamo.id} devuelto` });
        this.cargar();
      },
      error: (err) => this.mensaje.set({ tipo: 'mal', texto: mensajeDeError(err) }),
    });
  }
}

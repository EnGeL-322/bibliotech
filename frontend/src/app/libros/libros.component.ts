import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Libro, mensajeDeError } from '../models';
import { LibroService } from './libro.service';

/** Pantalla 1 - Catalogo de libros (RN-01). */
@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule],
  templateUrl: './libros.component.html',
})
export class LibrosComponent implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  readonly libros = signal<Libro[]>([]);
  readonly mensaje = signal<{ tipo: 'ok' | 'mal'; texto: string } | null>(null);

  readonly form = this.fb.nonNullable.group({
    isbn: ['', [Validators.required]],
    titulo: ['', [Validators.required]],
    autor: ['', [Validators.required]],
    ejemplaresDisponibles: [1, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (libros) => this.libros.set(libros),
      error: (err) => this.mensaje.set({ tipo: 'mal', texto: mensajeDeError(err, 'No se pudo cargar el catalogo') }),
    });
  }

  invalido(campo: 'isbn' | 'titulo' | 'autor' | 'ejemplaresDisponibles'): boolean {
    const c = this.form.controls[campo];
    return c.invalid && (c.touched || c.dirty);
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: (libro) => {
        this.mensaje.set({ tipo: 'ok', texto: `Libro "${libro.titulo}" registrado` });
        this.form.reset();
        this.cargar();
      },
      error: (err) => this.mensaje.set({ tipo: 'mal', texto: mensajeDeError(err) }),
    });
  }
}

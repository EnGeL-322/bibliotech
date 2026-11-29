export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: 'DISPONIBLE' | 'NO DISPONIBLE';
}

export interface Estudiante {
  id: number;
  nombre: string;
  dni: string;
  estado: 'ACTIVO' | 'INACTIVO';
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  estado: 'ACTIVO' | 'DEVUELTO';
  estudiante: Estudiante;
  libro: Libro;
}

/** Extrae el mensaje que envia el backend ({ mensaje: '...' }). */
export function mensajeDeError(err: any, porDefecto = 'No se pudo completar la operacion'): string {
  return err?.error?.mensaje ?? porDefecto;
}

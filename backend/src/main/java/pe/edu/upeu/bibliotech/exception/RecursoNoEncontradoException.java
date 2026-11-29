package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando un libro, estudiante o prestamo no existe. Responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) { super(mensaje); }
}

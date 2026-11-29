package pe.edu.upeu.bibliotech.exception;

/** Se lanza cuando una regla de negocio (RN-01..RN-04) no se cumple. Responde 400. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}

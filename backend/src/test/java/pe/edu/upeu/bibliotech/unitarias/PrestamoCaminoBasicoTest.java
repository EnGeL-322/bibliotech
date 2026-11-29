package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Metodo del camino basico.
 * registrarPrestamo(): 4 decisiones -> V(G) = 5 -> caminos C1..C5.
 * devolverLibro():     2 decisiones -> V(G) = 3 -> caminos D1..D3.
 */
class PrestamoCaminoBasicoTest {

    private PrestamoRepository prestamoRepo;
    private LibroRepository libroRepo;
    private EstudianteRepository estudianteRepo;
    private PrestamoService service;

    @BeforeEach
    void preparar() {
        prestamoRepo = mock(PrestamoRepository.class);
        libroRepo = mock(LibroRepository.class);
        estudianteRepo = mock(EstudianteRepository.class);
        service = new PrestamoService(prestamoRepo, libroRepo, estudianteRepo);
    }

    // ---------------- registrarPrestamo ----------------

    @Test
    @DisplayName("C1: 1-2-3(fin) libro inexistente -> 404")
    void c1_libroNoExiste() {
        when(libroRepo.findById(9L)).thenReturn(Optional.empty());
        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> service.registrarPrestamo(1L, 9L));
        assertEquals("El libro no existe", ex.getMessage());
    }

    @Test
    @DisplayName("C2: libro sin ejemplares -> rechazo")
    void c2_sinEjemplares() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro(1L, "1", "T", "A", 0)));
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(1L, 1L));
        assertEquals("No hay ejemplares disponibles", ex.getMessage());
    }

    @Test
    @DisplayName("C3: estudiante INACTIVO -> rechazo")
    void c3_estudianteInactivo() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro(1L, "1", "T", "A", 2)));
        when(estudianteRepo.existsByIdAndEstado(5L, EstadoEstudiante.ACTIVO)).thenReturn(false);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(5L, 1L));
        assertEquals("El estudiante no esta activo", ex.getMessage());
    }

    @Test
    @DisplayName("C4: estudiante con 3 prestamos activos (borde) -> rechazo")
    void c4_maximoPrestamos() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro(1L, "1", "T", "A", 2)));
        when(estudianteRepo.existsByIdAndEstado(5L, EstadoEstudiante.ACTIVO)).thenReturn(true);
        when(prestamoRepo.countByEstudianteIdAndEstado(5L, EstadoPrestamo.ACTIVO)).thenReturn(3L);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> service.registrarPrestamo(5L, 1L));
        assertEquals("El estudiante ya tiene 3 prestamos activos", ex.getMessage());
    }

    @Test
    @DisplayName("C5: todas las condiciones se cumplen (2 prestamos, borde) -> prestamo ACTIVO y baja un ejemplar")
    void c5_prestamoAutorizado() {
        Libro libro = new Libro(1L, "1", "T", "A", 2);
        Estudiante estudiante = new Estudiante(5L, "Ana", "70112233", EstadoEstudiante.ACTIVO);
        when(libroRepo.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepo.existsByIdAndEstado(5L, EstadoEstudiante.ACTIVO)).thenReturn(true);
        when(prestamoRepo.countByEstudianteIdAndEstado(5L, EstadoPrestamo.ACTIVO)).thenReturn(2L);
        when(estudianteRepo.findById(5L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepo.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo prestamo = service.registrarPrestamo(5L, 1L);

        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertNotNull(prestamo.getFechaPrestamo());
    }

    // ---------------- devolverLibro ----------------

    @Test
    @DisplayName("D-C1: prestamo inexistente -> 404")
    void d1_prestamoNoExiste() {
        when(prestamoRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.devolverLibro(99L));
    }

    @Test
    @DisplayName("D-C2: prestamo ya DEVUELTO -> rechazo")
    void d2_prestamoYaDevuelto() {
        Prestamo p = new Prestamo(new Estudiante(), new Libro(1L, "1", "T", "A", 1));
        p.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoRepo.findById(7L)).thenReturn(Optional.of(p));
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.devolverLibro(7L));
        assertEquals("El prestamo ya fue devuelto", ex.getMessage());
    }

    @Test
    @DisplayName("D-C3: prestamo ACTIVO -> pasa a DEVUELTO y sube un ejemplar")
    void d3_devolucionCorrecta() {
        Libro libro = new Libro(1L, "1", "T", "A", 0);
        Prestamo p = new Prestamo(new Estudiante(), libro);
        when(prestamoRepo.findById(7L)).thenReturn(Optional.of(p));
        when(prestamoRepo.save(p)).thenReturn(p);

        Prestamo devuelto = service.devolverLibro(7L);

        assertEquals(EstadoPrestamo.DEVUELTO, devuelto.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertEquals(Libro.DISPONIBLE, libro.getEstado());
    }
}

package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/** PrestamoService aislado de la base de datos con @Mock e @InjectMocks (Sesion 3). */
@ExtendWith(MockitoExtension.class)
class PrestamoServiceMockitoTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private PrestamoService prestamoService;

    @Test
    void debeRegistrarPrestamoYGuardarConVerifySave() {
        // Arrange
        Libro libro = new Libro(1L, "9780132350884", "Clean Code", "Robert C. Martin", 2);
        Estudiante ana = new Estudiante(1L, "Ana", "70112233", EstadoEstudiante.ACTIVO);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.existsByIdAndEstado(1L, EstadoEstudiante.ACTIVO)).thenReturn(true);
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(0L);
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo prestamo = prestamoService.registrarPrestamo(1L, 1L);

        // Assert
        ArgumentCaptor<Prestamo> captor = ArgumentCaptor.forClass(Prestamo.class);
        verify(prestamoRepository).save(captor.capture());
        verify(libroRepository).save(libro);
        assertSame(ana, captor.getValue().getEstudiante());
        assertEquals(EstadoPrestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }

    @Test
    void noDebeConsultarEstudianteNiGuardarSiLibroNoExiste() {
        when(libroRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(1L, 50L));

        verify(estudianteRepository, never()).existsByIdAndEstado(anyLong(), any());
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    void noDebeGuardarSiEstudianteInactivo() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro(1L, "1", "T", "A", 4)));
        when(estudianteRepository.existsByIdAndEstado(2L, EstadoEstudiante.ACTIVO)).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(2L, 1L));

        verify(prestamoRepository, never()).countByEstudianteIdAndEstado(anyLong(), any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void noDebeGuardarSiTieneTresPrestamosActivos() {
        Libro libro = new Libro(1L, "1", "T", "A", 4);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.existsByIdAndEstado(1L, EstadoEstudiante.ACTIVO)).thenReturn(true);
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        assertEquals(4, libro.getEjemplaresDisponibles(), "no debe descontar ejemplares");
        verify(prestamoRepository, never()).save(any());
        verifyNoMoreInteractions(libroRepository);
    }

    @Test
    void noDebeGuardarSiNoHayEjemplares() {
        when(libroRepository.findById(3L)).thenReturn(Optional.of(new Libro(3L, "3", "T", "A", 0)));

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 3L));

        verifyNoInteractions(estudianteRepository);
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void devolverDebeGuardarPrestamoYLibro() {
        Libro libro = new Libro(1L, "1", "T", "A", 1);
        Prestamo p = new Prestamo(new Estudiante(), libro);
        when(prestamoRepository.findById(4L)).thenReturn(Optional.of(p));
        when(prestamoRepository.save(p)).thenReturn(p);

        prestamoService.devolverLibro(4L);

        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(p);
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    void devolverInexistenteNoDebeGuardarNada() {
        when(prestamoRepository.findById(4L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(4L));

        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    void debeListarPrestamos() {
        when(prestamoRepository.findAll()).thenReturn(List.of(new Prestamo()));
        assertEquals(1, prestamoService.listar().size());
    }
}

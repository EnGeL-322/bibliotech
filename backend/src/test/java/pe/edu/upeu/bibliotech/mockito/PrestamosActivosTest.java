package pe.edu.upeu.bibliotech.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/** Practica 08 - Funcionalidad 5: consulta de prestamos activos de un estudiante. */
@ExtendWith(MockitoExtension.class)
class PrestamosActivosTest {

    @Mock private PrestamoRepository prestamoRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @InjectMocks private PrestamoService prestamoService;

    @Test
    @DisplayName("Escenario valido: devuelve solo los prestamos ACTIVOS del estudiante")
    void debeDevolverLosPrestamosActivosDelEstudiante() {
        // Arrange
        Estudiante ana = new Estudiante(1L, "Ana", "70112233", EstadoEstudiante.ACTIVO);
        Prestamo p1 = new Prestamo(ana, new Libro(1L, "111", "Clean Code", "Martin", 1));
        Prestamo p2 = new Prestamo(ana, new Libro(2L, "222", "Refactoring", "Fowler", 1));
        when(estudianteRepository.existsById(1L)).thenReturn(true);
        when(prestamoRepository.findByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO)).thenReturn(List.of(p1, p2));

        // Act
        List<Prestamo> activos = prestamoService.listarActivosDeEstudiante(1L);

        // Assert
        assertEquals(2, activos.size());
        assertTrue(activos.stream().allMatch(p -> p.getEstado() == EstadoPrestamo.ACTIVO));
        verify(prestamoRepository).findByEstudianteIdAndEstado(1L, EstadoPrestamo.ACTIVO);
    }

    @Test
    @DisplayName("Escenario valido: estudiante sin prestamos activos devuelve lista vacia")
    void debeDevolverListaVaciaSiNoTienePrestamosActivos() {
        when(estudianteRepository.existsById(2L)).thenReturn(true);
        when(prestamoRepository.findByEstudianteIdAndEstado(2L, EstadoPrestamo.ACTIVO)).thenReturn(List.of());

        assertTrue(prestamoService.listarActivosDeEstudiante(2L).isEmpty());
    }

    @Test
    @DisplayName("Escenario invalido: estudiante inexistente lanza 404 y no consulta prestamos")
    void debeLanzarExcepcionSiElEstudianteNoExiste() {
        // Arrange
        when(estudianteRepository.existsById(99L)).thenReturn(false);

        // Act + Assert
        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.listarActivosDeEstudiante(99L));
        assertEquals("El estudiante no existe", ex.getMessage());
        verify(prestamoRepository, never()).findByEstudianteIdAndEstado(anyLong(), any());
    }
}

package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** RN-01 Registrar libro: casos CP01 a CP06 de la Sesion 1 convertidos en pruebas con patron AAA. */
class LibroServiceTest {

    private LibroRepository libroRepository;
    private LibroService libroService;

    @BeforeEach
    void preparar() {
        libroRepository = mock(LibroRepository.class);
        libroService = new LibroService(libroRepository);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> {
            Libro l = inv.getArgument(0);
            l.setId(10L);
            return l;
        });
    }

    @Test
    @DisplayName("CP01 - Libro con datos validos se registra y queda DISPONIBLE")
    void cp01_debeRegistrarLibroValido() {
        // Arrange
        Libro libro = new Libro(null, "9786123050012", "Ingenieria de Software", "Ian Sommerville", 3);
        when(libroRepository.existsByIsbn("9786123050012")).thenReturn(false);
        // Act
        Libro guardado = libroService.registrar(libro);
        // Assert
        assertNotNull(guardado.getId());
        assertEquals(Libro.DISPONIBLE, guardado.getEstado());
        verify(libroRepository).save(libro);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("CP02 - ISBN vacio o nulo se rechaza")
    void cp02_noDebeRegistrarSinIsbn(String isbn) {
        // Arrange
        Libro libro = new Libro(null, isbn, "Clean Code", "Robert C. Martin", 2);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        // Assert
        assertEquals("El ISBN es obligatorio", ex.getMessage());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("CP03 - ISBN duplicado se rechaza")
    void cp03_noDebeRegistrarIsbnDuplicado() {
        // Arrange
        Libro libro = new Libro(null, "9780132350884", "Clean Code", "Robert C. Martin", 2);
        when(libroRepository.existsByIsbn("9780132350884")).thenReturn(true);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        // Assert
        assertEquals("Ya existe un libro con ese ISBN", ex.getMessage());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("CP04 - Titulo vacio se rechaza")
    void cp04_noDebeRegistrarSinTitulo() {
        Libro libro = new Libro(null, "9780201633610", "", "Erich Gamma", 1);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        assertEquals("El titulo es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP05 - Autor vacio se rechaza")
    void cp05_noDebeRegistrarSinAutor() {
        Libro libro = new Libro(null, "9780201633610", "Design Patterns", null, 1);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        assertEquals("El autor es obligatorio", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    @DisplayName("CP06 - Ejemplares negativos se rechazan")
    void cp06_noDebeRegistrarEjemplaresNegativos(int ejemplares) {
        Libro libro = new Libro(null, "9780201633610", "Design Patterns", "Erich Gamma", ejemplares);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        assertEquals("Los ejemplares no pueden ser negativos", ex.getMessage());
    }

    @Test
    @DisplayName("Borde - Ejemplares nulos se rechazan")
    void borde_noDebeRegistrarEjemplaresNulos() {
        Libro libro = new Libro(null, "9780201633610", "Design Patterns", "Erich Gamma", null);
        assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
    }

    @Test
    @DisplayName("Borde - Cero ejemplares es valido pero el libro queda NO DISPONIBLE")
    void borde_ceroEjemplaresQuedaNoDisponible() {
        // Arrange
        Libro libro = new Libro(null, " 9780201633610 ", "Design Patterns", "Erich Gamma", 0);
        when(libroRepository.existsByIsbn("9780201633610")).thenReturn(false);
        // Act
        Libro guardado = libroService.registrar(libro);
        // Assert
        assertAll(
                () -> assertEquals(Libro.NO_DISPONIBLE, guardado.getEstado()),
                () -> assertEquals("9780201633610", guardado.getIsbn(), "el ISBN se guarda sin espacios"));
    }

    @Test
    @DisplayName("Listar y buscar libros")
    void debeListarYBuscarLibros() {
        Libro libro = new Libro(1L, "111", "T", "A", 1);
        when(libroRepository.findAll()).thenReturn(List.of(libro));
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals(1, libroService.listar().size());
        assertSame(libro, libroService.buscar(1L));
        assertThrows(RecursoNoEncontradoException.class, () -> libroService.buscar(2L));
    }
}

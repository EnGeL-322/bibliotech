package pe.edu.upeu.bibliotech.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.service.EstudianteService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** RN-02 Registrar estudiante. */
class EstudianteServiceTest {

    private EstudianteRepository repository;
    private EstudianteService service;

    @BeforeEach
    void preparar() {
        repository = mock(EstudianteRepository.class);
        service = new EstudianteService(repository);
        when(repository.save(any(Estudiante.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Estudiante valido se registra con estado inicial ACTIVO")
    void debeRegistrarEstudianteActivo() {
        // Arrange: aunque el cliente envie INACTIVO, la regla obliga a ACTIVO
        Estudiante e = new Estudiante(null, "Ana Quispe", "70112233", EstadoEstudiante.INACTIVO);
        when(repository.existsByDni("70112233")).thenReturn(false);
        // Act
        Estudiante guardado = service.registrar(e);
        // Assert
        assertEquals(EstadoEstudiante.ACTIVO, guardado.getEstado());
        verify(repository).save(e);
    }

    @Test
    void noDebeRegistrarSinDni() {
        Estudiante e = new Estudiante(null, "Ana", null, null);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.registrar(e));
        assertEquals("El DNI es obligatorio", ex.getMessage());
    }

    @Test
    void noDebeRegistrarDniConFormatoInvalido() {
        Estudiante e = new Estudiante(null, "Ana", "1234", null);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.registrar(e));
        assertEquals("El DNI debe tener 8 digitos", ex.getMessage());
    }

    @Test
    void noDebeRegistrarSinNombre() {
        Estudiante e = new Estudiante(null, " ", "70112233", null);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.registrar(e));
        assertEquals("El nombre es obligatorio", ex.getMessage());
    }

    @Test
    void noDebeRegistrarDniDuplicado() {
        Estudiante e = new Estudiante(null, "Ana", "70112233", null);
        when(repository.existsByDni("70112233")).thenReturn(true);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> service.registrar(e));
        assertEquals("Ya existe un estudiante con ese DNI", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void debeListarEstudiantes() {
        when(repository.findAll()).thenReturn(List.of(new Estudiante()));
        assertEquals(1, service.listar().size());
    }
}

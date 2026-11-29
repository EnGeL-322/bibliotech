package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.PrestamoController;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Practica 08: GET /api/prestamos/estudiante/{id}/activos */
@WebMvcTest(PrestamoController.class)
class ActivosControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PrestamoService prestamoService;

    @Test
    void debeResponder200ConLosPrestamosActivos() throws Exception {
        Prestamo p = new Prestamo(new Estudiante(1L, "Ana", "70112233", EstadoEstudiante.ACTIVO),
                new Libro(1L, "111", "Clean Code", "Martin", 1));
        when(prestamoService.listarActivosDeEstudiante(1L)).thenReturn(List.of(p));

        mockMvc.perform(get("/api/prestamos/estudiante/1/activos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].estado").value("ACTIVO"));
    }

    @Test
    void debeResponder404SiElEstudianteNoExiste() throws Exception {
        when(prestamoService.listarActivosDeEstudiante(99L))
                .thenThrow(new RecursoNoEncontradoException("El estudiante no existe"));

        mockMvc.perform(get("/api/prestamos/estudiante/99/activos"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El estudiante no existe"));
    }
}

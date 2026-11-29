package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.EstudianteController;
import pe.edu.upeu.bibliotech.controller.PrestamoController;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.service.EstudianteService;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({PrestamoController.class, EstudianteController.class})
class PrestamoControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PrestamoService prestamoService;
    @MockitoBean private EstudianteService estudianteService;

    private Prestamo prestamo() {
        Prestamo p = new Prestamo(new Estudiante(1L, "Ana", "70112233", EstadoEstudiante.ACTIVO),
                new Libro(1L, "1", "T", "A", 1));
        p.setId(3L);
        return p;
    }

    @Test
    void registrarPrestamoDebeResponder201() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 1L)).thenReturn(prestamo());
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void prestamoSinDatosDebeResponder400() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devolverInexistenteDebeResponder404() throws Exception {
        when(prestamoService.devolverLibro(99L)).thenThrow(new RecursoNoEncontradoException("El prestamo no existe"));
        mockMvc.perform(put("/api/prestamos/99/devolucion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El prestamo no existe"));
    }

    @Test
    void devolverDebeResponder200() throws Exception {
        Prestamo p = prestamo();
        p.setEstado(EstadoPrestamo.DEVUELTO);
        when(prestamoService.devolverLibro(3L)).thenReturn(p);
        mockMvc.perform(put("/api/prestamos/3/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
    }

    @Test
    void listadosDebenResponder200() throws Exception {
        when(prestamoService.listar()).thenReturn(List.of(prestamo()));
        when(estudianteService.listar()).thenReturn(List.of());
        mockMvc.perform(get("/api/prestamos")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/estudiantes")).andExpect(status().isOk());
    }

    @Test
    void registrarEstudianteDebeResponder201() throws Exception {
        when(estudianteService.registrar(any(Estudiante.class)))
                .thenReturn(new Estudiante(1L, "Ana", "70112233", EstadoEstudiante.ACTIVO));
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"dni\":\"70112233\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    void idNoNumericoDebeResponder400() throws Exception {
        mockMvc.perform(put("/api/prestamos/abc/devolucion")).andExpect(status().isBadRequest());
    }
}

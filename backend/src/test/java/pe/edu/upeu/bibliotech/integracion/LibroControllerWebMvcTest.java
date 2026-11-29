package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.controller.LibroController;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.service.LibroService;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Prueba de controlador con @WebMvcTest + MockMvc (Sesion 4). Solo se carga la capa web. */
@WebMvcTest(LibroController.class)
class LibroControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private LibroService libroService;

    @Test
    void listarDebeResponder200ConEstadoCalculado() throws Exception {
        when(libroService.listar()).thenReturn(List.of(
                new Libro(1L, "9780132350884", "Clean Code", "Robert C. Martin", 2),
                new Libro(2L, "9780201633610", "Design Patterns", "Erich Gamma", 0)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$[1].estado").value("NO DISPONIBLE"));
    }

    @Test
    void registrarDebeResponder201() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenReturn(new Libro(5L, "9786123050012", "Ingenieria de Software", "Sommerville", 3));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn":"9786123050012","titulo":"Ingenieria de Software",
                                 "autor":"Sommerville","ejemplaresDisponibles":3}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
    }

    @Test
    void datoInvalidoDebeResponder400ConMensaje() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new ReglaNegocioException("Los ejemplares no pueden ser negativos"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"1\",\"titulo\":\"T\",\"autor\":\"A\",\"ejemplaresDisponibles\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Los ejemplares no pueden ser negativos"));
    }

    @Test
    void jsonMalFormadoDebeResponder400SinTrazas() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{isbn:"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("Exception"))));
    }

    @Test
    void libroInexistenteDebeResponder404() throws Exception {
        when(libroService.buscar(99L)).thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }

    @Test
    void errorInesperadoDebeResponder500SinDetallesInternos() throws Exception {
        when(libroService.listar()).thenThrow(new IllegalStateException("SQL: select * from libros"));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("SQL"))));
    }
}

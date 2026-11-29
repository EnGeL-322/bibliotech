package pe.edu.upeu.bibliotech.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * @SpringBootTest del flujo completo (controlador + servicio + JPA) con base H2 de prueba
 * y datos controlados que se crean antes de cada prueba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PrestamoFlujoIntegracionTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;
    @Autowired private PrestamoRepository prestamoRepository;

    private Long libroId;
    private Long libroSinStockId;
    private Long estudianteId;

    @BeforeEach
    void datosControlados() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        libroId = libroRepository.save(new Libro(null, "9780132350884", "Clean Code", "Robert C. Martin", 2)).getId();
        libroSinStockId = libroRepository.save(new Libro(null, "9780201633610", "Design Patterns", "Gamma", 0)).getId();
        estudianteId = estudianteRepository.save(new Estudiante(null, "Ana", "70112233", EstadoEstudiante.ACTIVO)).getId();
    }

    private String json(Long est, Long libro) {
        return "{\"estudianteId\":" + est + ",\"libroId\":" + libro + "}";
    }

    @Test
    void registrarPrestamoBajaUnEjemplar() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(json(estudianteId, libroId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

        assertEquals(1, libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles());
    }

    @Test
    void sinEjemplaresSeRechaza() throws Exception {
        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content(json(estudianteId, libroSinStockId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No hay ejemplares disponibles"));
        assertEquals(0, prestamoRepository.count());
    }

    @Test
    void devolverRestituyeElEjemplar() throws Exception {
        String respuesta = mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(estudianteId, libroId)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long prestamoId = Long.valueOf(respuesta.replaceAll(".*?\"id\":(\\d+).*", "$1"));

        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));

        assertEquals(2, libroRepository.findById(libroId).orElseThrow().getEjemplaresDisponibles());
        mockMvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion")).andExpect(status().isBadRequest());
    }

    @Test
    void registrarLibroInvalidoEnLaApiRealDevuelve400() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"\",\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/libros")).andExpect(status().isOk());
    }
}

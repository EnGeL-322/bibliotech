package pe.edu.upeu.bibliotech.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.bibliotech.dto.PrestamoRequest;
import pe.edu.upeu.bibliotech.model.Prestamo;
import pe.edu.upeu.bibliotech.service.PrestamoService;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    /** Practica 08: prestamos ACTIVOS de un estudiante (404 si el estudiante no existe). */
    @GetMapping("/estudiante/{estudianteId}/activos")
    public List<Prestamo> activosDeEstudiante(@PathVariable Long estudianteId) {
        return prestamoService.listarActivosDeEstudiante(estudianteId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo registrar(@Valid @RequestBody PrestamoRequest request) {
        return prestamoService.registrarPrestamo(request.estudianteId(), request.libroId());
    }

    @PutMapping("/{id}/devolucion")
    public Prestamo devolver(@PathVariable Long id) {
        return prestamoService.devolverLibro(id);
    }
}

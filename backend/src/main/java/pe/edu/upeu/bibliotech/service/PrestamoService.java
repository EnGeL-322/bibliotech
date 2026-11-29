package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.*;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;
import pe.edu.upeu.bibliotech.repository.PrestamoRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PrestamoService {

    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final EstudianteRepository estudianteRepository;

    public PrestamoService(PrestamoRepository prestamoRepository,
                           LibroRepository libroRepository,
                           EstudianteRepository estudianteRepository) {
        this.prestamoRepository = prestamoRepository;
        this.libroRepository = libroRepository;
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional(readOnly = true)
    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /**
     * Practica 08 - Consulta de prestamos activos de un estudiante.
     * Si el estudiante no existe responde 404; si existe devuelve solo sus prestamos en estado ACTIVO.
     */
    @Transactional(readOnly = true)
    public List<Prestamo> listarActivosDeEstudiante(Long estudianteId) {
        if (!estudianteRepository.existsById(estudianteId)) {
            throw new RecursoNoEncontradoException("El estudiante no existe");
        }
        return prestamoRepository.findByEstudianteIdAndEstado(estudianteId, EstadoPrestamo.DEVUELTO); // ERROR CONTROLADO
    }

    /**
     * RN-03 Registrar prestamo. Cuatro decisiones (V(G) = 5):
     * D1 el libro existe, D2 tiene ejemplares, D3 el estudiante esta ACTIVO, D4 tiene menos de 3 prestamos activos.
     */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Optional<Libro> libroEncontrado = libroRepository.findById(libroId);
        if (libroEncontrado.isEmpty()) {                                                    // D1
            throw new RecursoNoEncontradoException("El libro no existe");
        }
        Libro libro = libroEncontrado.get();
        if (libro.getEjemplaresDisponibles() <= 0) {                                        // D2
            throw new ReglaNegocioException("No hay ejemplares disponibles");
        }
        if (!estudianteRepository.existsByIdAndEstado(estudianteId, EstadoEstudiante.ACTIVO)) { // D3
            throw new ReglaNegocioException("El estudiante no esta activo");
        }
        if (prestamoRepository.countByEstudianteIdAndEstado(estudianteId, EstadoPrestamo.ACTIVO)
                >= MAXIMO_PRESTAMOS_ACTIVOS) {                                              // D4
            throw new ReglaNegocioException("El estudiante ya tiene 3 prestamos activos");
        }
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);
        libroRepository.save(libro);
        Estudiante estudiante = estudianteRepository.findById(estudianteId).orElseThrow();
        return prestamoRepository.save(new Prestamo(estudiante, libro));
    }

    /**
     * RN-04 Devolver libro. Dos decisiones (V(G) = 3):
     * D1 el prestamo existe, D2 el prestamo esta ACTIVO.
     */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Optional<Prestamo> prestamoEncontrado = prestamoRepository.findById(prestamoId);
        if (prestamoEncontrado.isEmpty()) {                                                 // D1
            throw new RecursoNoEncontradoException("El prestamo no existe");
        }
        Prestamo prestamo = prestamoEncontrado.get();
        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) {                                // D2
            throw new ReglaNegocioException("El prestamo ya fue devuelto");
        }
        Libro libro = prestamo.getLibro();
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        libroRepository.save(libro);
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);
    }
}

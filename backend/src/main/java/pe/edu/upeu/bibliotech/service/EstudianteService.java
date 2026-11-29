package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;

import java.util.List;

/** RN-02 Registrar estudiante: DNI obligatorio (8 digitos) y unico; nombre obligatorio; estado inicial ACTIVO. */
@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    @Transactional
    public Estudiante registrar(Estudiante estudiante) {
        String dni = estudiante.getDni() == null ? "" : estudiante.getDni().trim();
        if (dni.isEmpty()) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (!dni.matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener 8 digitos");
        }
        if (estudiante.getNombre() == null || estudiante.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
        if (estudianteRepository.existsByDni(dni)) {
            throw new ReglaNegocioException("Ya existe un estudiante con ese DNI");
        }
        estudiante.setId(null);
        estudiante.setDni(dni);
        estudiante.setNombre(estudiante.getNombre().trim());
        estudiante.setEstado(EstadoEstudiante.ACTIVO);
        return estudianteRepository.save(estudiante);
    }
}

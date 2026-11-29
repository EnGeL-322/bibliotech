package pe.edu.upeu.bibliotech.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import pe.edu.upeu.bibliotech.model.EstadoEstudiante;
import pe.edu.upeu.bibliotech.model.Estudiante;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.EstudianteRepository;
import pe.edu.upeu.bibliotech.repository.LibroRepository;

/** Datos de prueba solo para el perfil dev (no se ejecuta en test ni en prod). */
@Configuration
@Profile("dev")
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatos(LibroRepository libros, EstudianteRepository estudiantes) {
        return args -> {
            if (libros.count() == 0) {
                libros.save(new Libro(null, "9786123050012", "Ingenieria de Software", "Ian Sommerville", 3));
                libros.save(new Libro(null, "9780132350884", "Clean Code", "Robert C. Martin", 2));
                libros.save(new Libro(null, "9780201633610", "Design Patterns", "Erich Gamma", 0));
            }
            if (estudiantes.count() == 0) {
                estudiantes.save(new Estudiante(null, "Ana Quispe Mamani", "70112233", EstadoEstudiante.ACTIVO));
                estudiantes.save(new Estudiante(null, "Luis Condori Apaza", "70445566", EstadoEstudiante.INACTIVO));
            }
        };
    }
}

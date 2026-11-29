package pe.edu.upeu.bibliotech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.bibliotech.exception.RecursoNoEncontradoException;
import pe.edu.upeu.bibliotech.exception.ReglaNegocioException;
import pe.edu.upeu.bibliotech.model.Libro;
import pe.edu.upeu.bibliotech.repository.LibroRepository;

import java.util.List;

/** RN-01 Registrar libro: ISBN obligatorio y unico; titulo y autor obligatorios; ejemplares >= 0. */
@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @Transactional(readOnly = true)
    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
    }

    @Transactional
    public Libro registrar(Libro libro) {
        if (estaVacio(libro.getIsbn())) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (estaVacio(libro.getTitulo())) {
            throw new ReglaNegocioException("El titulo es obligatorio");
        }
        if (estaVacio(libro.getAutor())) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (libro.getEjemplaresDisponibles() == null || libro.getEjemplaresDisponibles() < 0) {
            throw new ReglaNegocioException("Los ejemplares no pueden ser negativos");
        }
        String isbn = libro.getIsbn().trim();
        if (libroRepository.existsByIsbn(isbn)) {
            throw new ReglaNegocioException("Ya existe un libro con ese ISBN");
        }
        libro.setId(null);
        libro.setIsbn(isbn);
        libro.setTitulo(libro.getTitulo().trim());
        libro.setAutor(libro.getAutor().trim());
        return libroRepository.save(libro);
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}

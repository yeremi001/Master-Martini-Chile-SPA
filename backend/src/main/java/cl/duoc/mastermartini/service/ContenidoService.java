package cl.duoc.mastermartini.service;

import cl.duoc.mastermartini.model.Contenido;
import cl.duoc.mastermartini.repository.ContenidoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ContenidoService {

    static final Set<String> TIPOS = Set.of("RECETA", "VIDEO", "CURSO");
    static final Set<String> CATEGORIAS = Set.of(
            "CHOCOLATERIA", "PASTELERIA_VITRINA", "HELADERIA", "BOLLERIA",
            "MASAS_HOJA", "GALLETAS", "EMPANADAS", "HORNEO");

    private final ContenidoRepository repositorio;

    public ContenidoService(ContenidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Contenido> obtenerContenidos() {
        return repositorio.findAll();
    }

    public Optional<Contenido> obtenerPorId(Long id) {
        return repositorio.findById(id);
    }

    /** Guarda un contenido. Si llega sin id (alta desde la app) se asigna el siguiente disponible. */
    public Contenido guardarContenido(Contenido contenido) {
        if (contenido.getId() == null || contenido.getId() <= 0) {
            contenido.setId(siguienteId());
        }
        return repositorio.save(contenido);
    }

    /** Reemplaza los datos de un contenido existente. Devuelve vacío si no existe. */
    public Optional<Contenido> actualizarContenido(Long id, Contenido datos) {
        if (!repositorio.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        return Optional.of(repositorio.save(datos));
    }

    public boolean eliminarContenido(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }

    /** Revisa los campos obligatorios. Devuelve el mensaje de error o null si todo está bien. */
    public String validar(Contenido c) {
        if (esVacio(c.getTitulo()) || c.getTitulo().trim().length() < 4) {
            return "El título es obligatorio (mínimo 4 caracteres).";
        }
        if (esVacio(c.getDescripcion()) || c.getDescripcion().trim().length() < 10) {
            return "La descripción es obligatoria (mínimo 10 caracteres).";
        }
        if (c.getTipo() == null || !TIPOS.contains(c.getTipo())) {
            return "El tipo debe ser RECETA, VIDEO o CURSO.";
        }
        if (c.getCategoria() == null || !CATEGORIAS.contains(c.getCategoria())) {
            return "La categoría no es válida.";
        }
        if (esVacio(c.getDuracion())) {
            return "La duración es obligatoria.";
        }
        if (esVacio(c.getNivel())) {
            return "El nivel es obligatorio.";
        }
        return null;
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    private Long siguienteId() {
        return repositorio.findTopByOrderByIdDesc()
                .map(ultimo -> ultimo.getId() + 1)
                .orElse(1L);
    }
}

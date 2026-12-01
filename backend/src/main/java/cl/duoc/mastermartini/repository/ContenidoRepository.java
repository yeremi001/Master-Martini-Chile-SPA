package cl.duoc.mastermartini.repository;

import cl.duoc.mastermartini.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContenidoRepository extends JpaRepository<Contenido, Long> {

    /** Contenido con el id más alto, para calcular el id del siguiente contenido nuevo. */
    Optional<Contenido> findTopByOrderByIdDesc();
}

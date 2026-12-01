package cl.duoc.mastermartini.service;

import cl.duoc.mastermartini.model.Contenido;
import cl.duoc.mastermartini.repository.ContenidoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContenidoServiceTest {

    private final ContenidoRepository repositorio = mock(ContenidoRepository.class);
    private final ContenidoService servicio = new ContenidoService(repositorio);

    private Contenido valido(Long id) {
        return new Contenido(id, "Brownie fácil", "Receta simple de brownie húmedo", "RECETA",
                "CHOCOLATERIA", "25 min", "Básico", List.of("Mezclar"), null);
    }

    @Test
    void obtenerContenidosDevuelveLosDatosDelRepositorio() {
        when(repositorio.findAll()).thenReturn(List.of(valido(1L)));

        List<Contenido> resultado = servicio.obtenerContenidos();

        assertEquals(1, resultado.size());
        assertEquals("Brownie fácil", resultado.get(0).getTitulo());
        verify(repositorio).findAll();
    }

    @Test
    void obtenerPorIdInexistenteDevuelveVacio() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertTrue(servicio.obtenerPorId(99L).isEmpty());
    }

    @Test
    void guardarContenidoConIdLoConserva() {
        Contenido c = valido(7L);
        when(repositorio.save(c)).thenReturn(c);

        assertEquals(7L, servicio.guardarContenido(c).getId());
        verify(repositorio).save(c);
    }

    @Test
    void guardarContenidoSinIdAsignaElSiguiente() {
        when(repositorio.findTopByOrderByIdDesc()).thenReturn(Optional.of(valido(12L)));
        when(repositorio.save(any(Contenido.class))).thenAnswer(inv -> inv.getArgument(0));

        Contenido guardado = servicio.guardarContenido(valido(null));

        assertEquals(13L, guardado.getId());
    }

    @Test
    void guardarContenidoConTablaVaciaEmpiezaEnUno() {
        when(repositorio.findTopByOrderByIdDesc()).thenReturn(Optional.empty());
        when(repositorio.save(any(Contenido.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(1L, servicio.guardarContenido(valido(null)).getId());
    }

    @Test
    void actualizarContenidoExistenteMantieneElId() {
        when(repositorio.existsById(3L)).thenReturn(true);
        when(repositorio.save(any(Contenido.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Contenido> resultado = servicio.actualizarContenido(3L, valido(null));

        assertTrue(resultado.isPresent());
        assertEquals(3L, resultado.get().getId());
    }

    @Test
    void actualizarContenidoInexistenteDevuelveVacio() {
        when(repositorio.existsById(99L)).thenReturn(false);

        assertTrue(servicio.actualizarContenido(99L, valido(null)).isEmpty());
        verify(repositorio, never()).save(any(Contenido.class));
    }

    @Test
    void eliminarContenidoExistenteDevuelveTrue() {
        when(repositorio.existsById(1L)).thenReturn(true);

        assertTrue(servicio.eliminarContenido(1L));
        verify(repositorio).deleteById(1L);
    }

    @Test
    void eliminarContenidoInexistenteDevuelveFalse() {
        when(repositorio.existsById(99L)).thenReturn(false);

        assertFalse(servicio.eliminarContenido(99L));
        verify(repositorio, never()).deleteById(anyLong());
    }

    @Test
    void validarAceptaUnContenidoCompleto() {
        assertNull(servicio.validar(valido(1L)));
    }

    @Test
    void validarRechazaTituloCorto() {
        Contenido c = valido(1L);
        c.setTitulo("ab");
        assertNotNull(servicio.validar(c));
    }

    @Test
    void validarRechazaTipoInvalido() {
        Contenido c = valido(1L);
        c.setTipo("PODCAST");
        assertEquals("El tipo debe ser RECETA, VIDEO o CURSO.", servicio.validar(c));
    }

    @Test
    void validarRechazaCategoriaInvalida() {
        Contenido c = valido(1L);
        c.setCategoria("SUSHI");
        assertEquals("La categoría no es válida.", servicio.validar(c));
    }

    @Test
    void validarRechazaDuracionVacia() {
        Contenido c = valido(1L);
        c.setDuracion("  ");
        assertEquals("La duración es obligatoria.", servicio.validar(c));
    }
}

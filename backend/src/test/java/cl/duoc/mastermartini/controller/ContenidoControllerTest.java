package cl.duoc.mastermartini.controller;

import cl.duoc.mastermartini.model.Contenido;
import cl.duoc.mastermartini.service.ContenidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas HTTP del controlador con el servicio simulado (no usa base de datos). */
class ContenidoControllerTest {

    private static final String JSON_VALIDO = """
            {
              "titulo": "Pan amasado",
              "descripcion": "Receta de pan amasado chileno",
              "tipo": "RECETA",
              "categoria": "HORNEO",
              "duracion": "40 min",
              "nivel": "Básico",
              "aprenderas": ["Amasado"]
            }
            """;

    private ContenidoService servicio;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        servicio = mock(ContenidoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ContenidoController(servicio)).build();
    }

    private Contenido ejemplo(Long id) {
        return new Contenido(id, "Pan amasado", "Receta de pan amasado chileno", "RECETA",
                "HORNEO", "40 min", "Básico", List.of("Amasado"), null);
    }

    @Test
    void getContenidosDevuelve200() throws Exception {
        when(servicio.obtenerContenidos()).thenReturn(List.of(ejemplo(1L)));

        mockMvc.perform(get("/api/contenidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Pan amasado"));
    }

    @Test
    void getContenidoPorIdDevuelve200() throws Exception {
        when(servicio.obtenerPorId(1L)).thenReturn(Optional.of(ejemplo(1L)));

        mockMvc.perform(get("/api/contenidos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoria").value("HORNEO"));
    }

    @Test
    void getContenidoInexistenteDevuelve404() throws Exception {
        when(servicio.obtenerPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/contenidos/99")).andExpect(status().isNotFound());
    }

    @Test
    void postValidoDevuelve201() throws Exception {
        when(servicio.validar(any(Contenido.class))).thenReturn(null);
        when(servicio.guardarContenido(any(Contenido.class))).thenReturn(ejemplo(13L));

        mockMvc.perform(post("/api/contenidos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(13));
    }

    @Test
    void postInvalidoDevuelve400ConMensaje() throws Exception {
        when(servicio.validar(any(Contenido.class))).thenReturn("El título es obligatorio (mínimo 4 caracteres).");

        mockMvc.perform(post("/api/contenidos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El título es obligatorio (mínimo 4 caracteres)."));
    }

    @Test
    void putExistenteDevuelve200() throws Exception {
        when(servicio.validar(any(Contenido.class))).thenReturn(null);
        when(servicio.actualizarContenido(eq(1L), any(Contenido.class))).thenReturn(Optional.of(ejemplo(1L)));

        mockMvc.perform(put("/api/contenidos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk());
    }

    @Test
    void putInexistenteDevuelve404() throws Exception {
        when(servicio.validar(any(Contenido.class))).thenReturn(null);
        when(servicio.actualizarContenido(eq(99L), any(Contenido.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/contenidos/99").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteExistenteDevuelve204() throws Exception {
        when(servicio.eliminarContenido(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/contenidos/1")).andExpect(status().isNoContent());
    }

    @Test
    void deleteInexistenteDevuelve404() throws Exception {
        when(servicio.eliminarContenido(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/contenidos/99")).andExpect(status().isNotFound());
    }
}

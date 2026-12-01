package cl.duoc.mastermartini.config;

import cl.duoc.mastermartini.model.Contenido;
import cl.duoc.mastermartini.repository.ContenidoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Carga los 12 contenidos iniciales la primera vez (si la tabla está vacía). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ContenidoRepository repositorio;

    public DatosIniciales(ContenidoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() == 0) {
            repositorio.saveAll(List.of(
                new Contenido(
                        1L,
                        "Brownie de chocolate fácil",
                        "Receta simple para preparar un brownie húmedo, ideal para vender por porción en tu local.",
                        "RECETA", "CHOCOLATERIA",
                        "25 min", "Básico",
                        List.of("Medir y mezclar ingredientes", "Punto de horneado", "Corte y presentación por porción"),
                        null
                ),
                new Contenido(
                        2L,
                        "Atemperado de chocolate paso a paso",
                        "Video técnico que muestra la técnica de atemperado para lograr brillo y buen quiebre.",
                        "VIDEO", "CHOCOLATERIA",
                        "12 min", "Intermedio",
                        List.of("Curva de temperatura", "Atemperado en mesa", "Errores frecuentes"),
                        "https://www.youtube.com/watch?v=v_WinlHRQt0"
                ),
                new Contenido(
                        3L,
                        "Curso de chocolatería de especialidad",
                        "Curso por módulos para profesionales: bombones, rellenos y moldeado.",
                        "CURSO", "CHOCOLATERIA",
                        "6 clases", "Avanzado",
                        List.of("Bombones y rellenos", "Moldeado", "Conservación y costos"),
                        null
                ),
                new Contenido(
                        4L,
                        "Torta de vitrina: bizcocho y relleno",
                        "Receta base de pastelería de vitrina con bizcocho húmedo y relleno estable.\n\nIngredientes - Bizcocho:\n• 4 huevos\n• 200g de azúcar\n• 200g de harina\n• 100ml de leche\n• 80ml de aceite\n• 1 cucharada de polvo de hornear\n\nIngredientes - Relleno:\n• 500ml de crema de leche\n• 200g de dulce de leche\n• Mermelada al gusto",
                        "RECETA", "PASTELERIA_VITRINA",
                        "45 min", "Intermedio",
                        List.of("Bizcocho base", "Relleno estable", "Decoración simple"),
                        null
                ),
                new Contenido(
                        5L,
                        "Montaje y conservación de vitrina",
                        "Video con recomendaciones para exhibir y conservar productos de pastelería.",
                        "VIDEO", "PASTELERIA_VITRINA",
                        "10 min", "Básico",
                        List.of("Orden visual", "Temperaturas de exhibición", "Rotación de productos"),
                        "https://www.youtube.com/watch?v=vmC2JpTvrLM"
                ),
                new Contenido(
                        6L,
                        "Base de helado artesanal",
                        "Receta de base cremosa para helados, con variantes de sabores.\n\nIngredientes:\n• 500ml de crema de leche\n• 250ml de leche entera\n• 150g de azúcar\n• 5 yemas de huevo\n• 1 cucharada de extracto de vainilla\n• 10g de estabilizante (opcional)",
                        "RECETA", "HELADERIA",
                        "40 min", "Intermedio",
                        List.of("Equilibrio de ingredientes", "Maduración de la base", "Variantes de sabor"),
                        "https://www.youtube.com/watch?v=KhhA9pAJZxA"
                ),
                new Contenido(
                        7L,
                        "Curso de heladería para emprendedores",
                        "Curso introductorio para iniciar una heladería: producción, vitrina y costos.",
                        "CURSO", "HELADERIA",
                        "4 clases", "Básico",
                        List.of("Producción diaria", "Presentación en vitrina", "Cálculo de costos"),
                        null
                ),
                new Contenido(
                        8L,
                        "Croissant: laminado y fermentación",
                        "Video técnico sobre el laminado de la masa y el control de la fermentación.",
                        "VIDEO", "BOLLERIA",
                        "18 min", "Avanzado",
                        List.of("Laminado", "Fermentación controlada", "Horneado"),
                        "https://www.youtube.com/watch?v=1yv3Kb7KdEk"
                ),
                new Contenido(
                        9L,
                        "Masa de hojaldre rápida",
                        "Receta práctica de masa de hoja para preparaciones dulces y saladas.\n\nIngredientes:\n• 250g de harina\n• 125g de mantequilla fría cortada en cubos\n• 75ml de agua fría\n• 5g de sal\n• 15ml de vinagre blanco",
                        "RECETA", "MASAS_HOJA",
                        "35 min", "Intermedio",
                        List.of("Dobleces", "Reposo de la masa", "Usos de la masa"),
                        null
                ),
                new Contenido(
                        10L,
                        "Galletas de mantequilla para vender",
                        "Receta de galletas con buen rendimiento para pequeños negocios.\n\nIngredientes:\n• 200g de mantequilla\n• 120g de azúcar\n• 280g de harina de trigo\n• 1 cucharada de esencia de vainilla",
                        "RECETA", "GALLETAS",
                        "30 min", "Básico",
                        List.of("Mezcla y reposo", "Cortes uniformes", "Envasado"),
                        null
                ),
                new Contenido(
                        11L,
                        "Empanadas de pino al horno",
                        "Receta clásica de empanadas de horno con masa resistente y relleno jugoso.\n\nIngredientes - Masa:\n• 500g de harina\n• 1 cucharada de sal\n• 1 huevo\n• 150g de mantequilla\n• Agua tibia\n\nIngredientes - Relleno:\n• 500g de carne molida\n• 2 cebollas en corte pluma\n• 2 huevos duros picados\n• 100g de aceitunas negras picadas\n• Comino y orégano al gusto",
                        "RECETA", "EMPANADAS",
                        "60 min", "Intermedio",
                        List.of("Masa para armar", "Relleno de pino", "Repulgue y horneado"),
                        null
                ),
                new Contenido(
                        12L,
                        "Curso de productos de horneo",
                        "Curso para ampliar la oferta de horneo de tu panadería o casino.",
                        "CURSO", "HORNEO",
                        "5 clases", "Intermedio",
                        List.of("Masas base", "Control de horno", "Planificación de producción"),
                        null
                )
            ));
        }
        System.out.println("Datos H2: " + repositorio.count() + " contenidos");
    }
}

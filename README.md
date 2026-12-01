# Master Martini Academia - App movil + microservicio (DSY1105 · Evaluacion final)

## Resumen del Proyecto

Master Martini Academia es una solucion movil disenada como prototipo academico para centralizar la entrega de contenido tecnico, recetas de autor y capacitaciones digitales dirigidas a clientes y prospectos de Master Martini Chile SPA (comercializadora de insumos para alimentos).

La aplicacion resuelve la problematica actual de la empresa, la cual difunde sus contenidos audiovisuales de forma informal y desestructurada a traves de canales como WhatsApp y YouTube. Este MVP centraliza dicha oferta formativa mediante una arquitectura nativa Android (Kotlin, Jetpack Compose, Material 3 y MVVM) enfocada en tres pilares principales:

1. **Centralizacion de contenidos:** Organizacion estructurada de recetas, videos tecnicos y cursos formativos.
2. **Accesibilidad e inclusion:** Diseno pensado en emprendedores mayores de 50 anos o con dificultades visuales, ofreciendo opciones de adaptacion como modo de Texto Grande y layouts adaptables segun el dispositivo (Window Size Classes).
3. **Segmentacion de usuarios:** Sistema de recomendaciones personalizadas basado en una encuesta inicial de intereses editable desde el perfil del usuario.

> Todos los datos son ficticios o sinteticos. No se usan datos personales reales ni material interno no autorizado.

---

## Integrantes

| Nombre y apellido | Rol en el equipo |
|---|---|
| Yeremi Vásquez | Lead UI/UX Developer & Accessibility Specialist |
| Benjamín Salas | Backend & Data Architecture Lead |

**Equipo N.º:** 11 · **Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles · **Docente:** Diego Cares

---

## Contexto del caso

Master Martini difunde hoy sus videos por WhatsApp y YouTube, sin constancia ni segmentacion. La app busca una relacion mas fluida con clientes y prospectos (incluyendo emprendedores mayores de 50 anos y con dificultades visuales), reforzar la marca y mantener informacion de intereses segmentada, con posibilidad de escalar a la plataforma web.

---

## Funcionalidades implementadas

- **Splash:** Animacion y carga inicial con CircularProgressIndicator.
- **Login y Registro:** Validacion por campo, iconos, mensajes de error y estado de carga.
- **Encuesta de intereses:** Segmentacion editable desde el perfil.
- **Catalogo:** Contenidos con busqueda, filtros (receta / video / curso) y recomendaciones segun intereses.
- **Detalle:** Contenido, favoritos y opcion de compartir mediante Intent.
- **Favoritos:** Persistencia local de contenidos seleccionados.
- **Perfil:** Foto desde galeria o camara, datos del usuario, intereses, opcion de Texto grande (accesibilidad) y cierre de sesion.
- **Diseno adaptable:** Implementacion con Window Size Classes:
  * Barra inferior + 1 columna (compacta).
  * NavigationRail + 2 columnas (mediana).
  * 3 columnas (expandida).
- **Microservicio Spring Boot (carpeta `backend/`):** API REST `/api/contenidos` con H2; la app lista el catálogo desde el servidor y, según el rol, agrega, edita y elimina contenidos por Retrofit. Si el servidor está apagado, muestra datos de respaldo y un aviso.
- **API externa (TheMealDB):** pestaña *Postres del mundo* con buscador y receta completa.
- **Roles:** Cliente, Chef (agrega/edita) y Administrador (además elimina), elegidos al registrarse.
- **Pruebas unitarias:** 77 en Android y 24 en el backend. **APK firmado** con `keystore.properties`.
- **Animaciones:** Transiciones entre pantallas, AnimatedVisibility, AnimatedContent, animateColorAsState, spring en favoritos, Crossfade en la foto y animateContentSize.

---

## Estructura del proyecto

```text
app/src/main/java/com/mastermartini/app
├── model/        Modelos, enums, Rol, DTO del servidor y de TheMealDB
├── network/      ApiService (backend), ApiExternaService (TheMealDB), clientes Retrofit
├── data/         CatalogoRepository, PostresRepository, UserRepository (DataStore), ContenidoLocal (respaldo)
├── viewmodel/    App, Login, Registro, Contenido (catalogo + gestion), Postres
├── navigation/   Screen (rutas tipadas) y AppNavigation (NavHost)
├── util/         Validadores, ValidadorContenido, Seguridad (hash), FiltroContenido
└── ui/           theme, components, screens, utils
backend/          Spring Boot: controller / service / repository / model / config (H2)
docs/             DOCUMENTACION_TECNICA.md y ENTREGA.md
scripts/          Creacion del KeyStore para firmar el APK
```

## Como ejecutar (resumen)

1. **Backend (JDK 17+):** `cd backend` y `./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`). Comprobar `http://localhost:8080/api/contenidos`.
2. **App:** abrir la carpeta raiz en Android Studio (JDK 17). La URL del backend esta en `gradle.properties` (`backendUrl`): `10.0.2.2` para el emulador, la IP del PC para un telefono fisico.
3. **Primer uso:** crear cuenta con datos ficticios (RUT `12.345.678-5`, telefono `+56 9 1234 5678`, clave de 8+ caracteres con letras y numeros). Elegir *Chef* o *Administrador* para gestionar contenidos.
4. **Pruebas:** `./gradlew testDebugUnitTest` (app) y `cd backend && ./mvnw test`.
5. **APK firmado:** ver `docs/DOCUMENTACION_TECNICA.md`, seccion 7.

Detalle completo (arquitectura, API REST, requisitos de la evaluacion y pruebas): [`docs/DOCUMENTACION_TECNICA.md`](docs/DOCUMENTACION_TECNICA.md).

## Notas del MVP

- Existe una sola cuenta local por dispositivo (DataStore); la contrasena se guarda con hash SHA-256.
- Los endpoints del backend no tienen autenticacion: los roles son de demostracion.
- Los colores y el logo son provisionales a la espera de la identidad corporativa autorizada.
- Los videos tecnicos enlazan a YouTube; no se incluye material interno no autorizado.

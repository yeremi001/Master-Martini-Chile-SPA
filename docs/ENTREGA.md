# Guía de entrega – Evaluación Parcial 2 (DSY1105)

Esto NO se puede generar automáticamente: debe hacerlo la pareja con actividad real (el IE 2.3.2 vale 20 %).

## Checklist previo a la entrega (semana 11)
- [ ] Repositorio **GitHub público** con acceso al docente y a ambos integrantes.
- [ ] `README.md` con nombres, funcionalidades y pasos para ejecutar (completar tabla de integrantes).
- [ ] Commits de **ambos** integrantes, con mensajes técnicos (no "cambios" ni "listo").
- [ ] Tablero **Trello** compartido con listas Por hacer / En curso / Finalizado y tareas asignadas a cada uno.
- [ ] Código subido al **AVA grupal** (un solo integrante, mismos archivos que el repo).
- [ ] **AVA individual** activado por cada uno (nombre, apellido, N.º de equipo y nombre de la app).
- [ ] **No tocar el repositorio después de la fecha de entrega** (cualquier cambio = nota 1.0).
- [ ] Probar en un teléfono físico: galería, cámara, cancelar acción, cerrar y reabrir la app (persistencia).

## Flujo de ramas sugerido
`main` ← `develop` ← ramas `feature/*`

| Rama | Contenido | Mensaje de commit sugerido |
|---|---|---|
| `main` | Base del proyecto | `chore: inicio de proyecto y estructura base MVVM` |
| `feature/tema-navegacion` | Tema, rutas, MainScaffold | `feat: navegación con NavHost, rutas tipadas y barra inferior` |
| `feature/formularios` | Login, registro, validadores | `feat: formularios con validación por campo y mensajes visuales` |
| `feature/validaciones-test` | Tests de validadores | `test: pruebas unitarias de validación de RUT, correo y clave` |
| `feature/persistencia` | DataStore, sesión, favoritos | `feat: persistencia local con DataStore de perfil, sesión y favoritos` |
| `feature/catalogo-adaptable` | Home, detalle, favoritos | `feat: catálogo adaptable con Window Size Classes` |
| `feature/imagen-inteligente` | Cámara y galería | `feat: foto de perfil desde cámara y galería con FileProvider` |
| `feature/animaciones` | Animaciones y estados | `feat: animaciones de transición, favoritos y estados de carga` |
| `feature/accesibilidad` | Texto grande | `feat: modo texto grande para accesibilidad` |

Reparto sugerido: Estudiante 1 → formularios, validadores, persistencia. Estudiante 2 → navegación, catálogo,
cámara/galería. Ambos → animaciones, README y pruebas. Hagan *pull requests* y revísense mutuamente.

## Tablero Trello (tarjetas mínimas)
Por hacer / En curso / Finalizado, con tarjetas: Estructura MVVM · Tema y navegación · Login y registro ·
Validadores + tests · Persistencia DataStore · Catálogo adaptable · Detalle y favoritos · Perfil con cámara y galería ·
Animaciones · Accesibilidad · README · Entrega AVA. Cada tarjeta con responsable, checklist y captura de evidencia.

## Guion breve para la defensa
1. Problema del caso y usuarios (mayores de 50, baja alfabetización digital).
2. Flujo: registro → catálogo → favoritos → perfil con foto.
3. Arquitectura: dónde está la validación (`Validadores`) y cómo la UI solo observa `StateFlow`.
4. Persistencia: cerrar y reabrir la app y mostrar que se conserva sesión, favoritos, intereses y foto.
5. Recursos nativos: cámara (permiso + FileProvider) y galería; cancelar sin crashear.
6. Adaptabilidad: mostrar emulador compacto vs tablet.

---

# Evaluación final (Experiencias 2 y 3) – Checklist y guion de defensa

> La nota es **individual**. Si la app no corre en la defensa, los ítems siguientes se califican con nota mínima, y si no puedes explicar, ejecutar o modificar tu código se asume que no participaste.

## Antes de la defensa (hacerlo el día anterior, en el computador y el teléfono que usarás)
- [ ] `cd backend && ./mvnw spring-boot:run` y abrir `http://localhost:8080/api/contenidos` (deben verse 12 contenidos).
- [ ] App en el emulador **y** en el teléfono (APK firmado instalado). Para el teléfono: `backendUrl` con la IP del PC, mismo Wi-Fi, puerto 8080 permitido en el firewall.
- [ ] `./gradlew testDebugUnitTest` y `./mvnw test` en verde (tener abiertos los reportes).
- [ ] Cuentas de prueba creadas: una Cliente, una Chef y una Administrador (o borrar datos de la app y crearlas en vivo).
- [ ] Plan B: si el backend falla, la app sigue con datos de respaldo y avisa; tener esto ensayado.
- [ ] `keystore.properties` y `.jks` guardados fuera del repositorio.

## Guion de demostración (≈ 8 min)
1. **Material 3 y adaptabilidad:** catálogo en emulador compacto y tablet; modo *Texto grande*.
2. **Formularios validados:** registro con errores por campo (RUT inválido, clave sin números) y luego correcto; elegir rol.
3. **Navegación y estado:** pestañas, detalle, favoritos; mostrar que la UI solo observa `StateFlow`.
4. **Almacenamiento local:** cerrar y reabrir la app → sesión, favoritos, intereses, foto y rol se conservan (DataStore).
5. **Microservicio:** como Chef, agregar un contenido; verlo en `http://localhost:8080/api/contenidos`; editarlo; como Administrador, eliminarlo (204). Reiniciar el backend y mostrar que persiste en H2.
6. **API externa:** pestaña *Postres del mundo*, buscar un postre y abrir la receta.
7. **Pruebas:** ejecutar `ContenidoViewModelTest` y explicar el servidor falso.
8. **APK firmado:** mostrar `app-release.apk` instalado en el teléfono.

## Preguntas típicas que debes poder responder
- ¿Dónde está la validación y por qué no está en el Composable? (`util/Validadores`, `ValidadorContenido`.)
- ¿Qué pasa si el servidor está apagado? (`CatalogoRepository.obtener` captura el error y usa `ContenidoLocal`.)
- ¿Cómo sabe la app a qué servidor hablar? (`backendUrl` → `BuildConfig.BASE_URL` → `ClienteRetrofit`.)
- ¿Cómo se firma el APK? (`signingConfigs` en `app/build.gradle.kts` + `keystore.properties`.)
- ¿Qué hace cada capa del backend? (Controller recibe HTTP, Service valida y coordina, Repository accede a H2 con JPA.)
- Si te piden **modificar algo en vivo**: agregar un campo al contenido implica tocar `Contenido` (backend), `ContenidoDto`/`ContenidoSolicitud` y el mapper (app), y el formulario.

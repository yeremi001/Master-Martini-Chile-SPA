# Documentación técnica – Master Martini Academia (DSY1105 · Evaluación final)

## 1. Qué es
App Android nativa (Kotlin, Jetpack Compose, Material 3, MVVM) que centraliza recetas, videos técnicos y cursos de
Master Martini Chile SPA, con un **microservicio Spring Boot** que entrega y gestiona el catálogo y una **API externa**
(TheMealDB) con postres de inspiración. Todos los datos son ficticios.

## 2. Arquitectura

```text
Android (Jetpack Compose)                         Backend (Spring Boot, carpeta backend/)
  Screen ──► ViewModel (StateFlow/UiState)          Controller ──► Service ──► Repository (JPA) ──► H2 (archivo)
              └─► CatalogoRepository ──Retrofit──► /api/contenidos
              └─► PostresRepository  ──Retrofit──► https://www.themealdb.com (API externa)
              └─► UserRepository ──► DataStore (sesión, perfil, favoritos, rol, texto grande)
```

| Capa Android | Paquete `com.mastermartini.app` | Responsabilidad |
|---|---|---|
| Modelo | `model/` | `Contenido`, `Perfil`, `Rol`, enums, DTO del servidor, modelos de TheMealDB |
| Red | `network/` | `ApiService` (backend), `ApiExternaService` (TheMealDB), clientes Retrofit |
| Datos | `data/` | `CatalogoRepository`, `PostresRepository`, `UserRepository` (DataStore), `ContenidoMapper`, `ContenidoLocal` (respaldo) |
| Lógica | `viewmodel/` | `ContenidoViewModel`, `PostresViewModel`, `AppViewModel`, `LoginViewModel`, `RegistroViewModel` |
| Reglas | `util/` | `Validadores`, `ValidadorContenido`, `Seguridad` (SHA-256), `FiltroContenido` |
| UI | `ui/`, `navigation/` | Tema Material 3, componentes, pantallas, `NavHost` |

Regla de diseño: la UI solo observa `StateFlow` y llama funciones del ViewModel; las validaciones viven en `util/`
(Kotlin puro, por eso se prueban sin emulador); los repositorios reciben su API por parámetro (se reemplaza por una falsa en los tests).

## 3. Requisitos de la evaluación y dónde están

| Requisito | Implementación | Archivos clave |
|---|---|---|
| Diseño visual Material 3 | Tema propio, `TopAppBar`, `NavigationBar`/`NavigationRail`, `Card`, `FilterChip`, `AlertDialog`, `Snackbar`, FAB; layout adaptable con Window Size Classes (1/2/3 columnas) y modo *Texto grande* | `ui/theme/Theme.kt`, `ui/components/`, `ui/screens/` |
| Formularios validados | Registro (9 campos, RUT con módulo 11), login, encuesta, **gestión de contenidos** (7 campos) con error por campo en tiempo real | `util/Validadores.kt`, `util/ValidadorContenido.kt`, `ui/components/CampoTexto.kt`, `ui/components/GestionContenido.kt` |
| Navegación fluida | `NavHost` con rutas tipadas (`Screen`), transiciones animadas, barra inferior/rail, `popUpTo` en login/logout | `navigation/` |
| Gestión de estado | `StateFlow` + `UiState` inmutables (`ContenidoUiState`, `PostresUiState`, `RegistroUiState`), sealed interfaces para cargando/éxito/error | `viewmodel/` |
| Almacenamiento local | DataStore Preferences: cuenta (contraseña con hash SHA-256), sesión, rol, intereses, favoritos, foto, texto grande; foto copiada a almacenamiento interno | `data/UserRepository.kt` |
| Consumo de API externa | TheMealDB (`filter.php`, `lookup.php`): pestaña **Postres del mundo** con buscador y receta completa | `network/ApiExternaService.kt`, `data/PostresRepository.kt`, `ui/screens/PostresScreen.kt` |
| Microservicio Spring Boot | API REST `/api/contenidos` (GET, GET/{id}, POST, PUT, DELETE) con H2 persistente; la app lee y gestiona el catálogo por Retrofit | `backend/`, `network/ApiService.kt`, `data/CatalogoRepository.kt` |
| Pruebas unitarias | 77 pruebas Android (JUnit 4 + coroutines-test) y 24 del backend (JUnit 5 + Mockito + MockMvc) | `app/src/test/`, `backend/src/test/` |
| APK firmado | `signingConfig` release leída de `keystore.properties` | `app/build.gradle.kts`, `keystore.properties.example`, `scripts/` |
| Recursos nativos | Cámara (permiso en tiempo de ejecución + `FileProvider`), galería, `Intent` de compartir y de abrir video | `ui/screens/PerfilScreen.kt`, `DetalleScreen.kt` |
| Documentación técnica | Este documento, `README.md` y `docs/ENTREGA.md` | `docs/` |

## 4. Roles
El rol se elige al registrarse (demostración académica: no hay autenticación contra servidor).

| Rol | Puede |
|---|---|
| Cliente | Ver catálogo, favoritos, perfil, postres del mundo |
| Chef | Además **agregar** (POST) y **editar** (PUT) contenidos |
| Administrador | Además **eliminar** (DELETE) contenidos |

Los permisos se comprueban en `Rol` y se vuelven a validar dentro de `ContenidoViewModel.guardar/confirmarEliminar` (no solo se oculta el botón).

## 5. API REST del microservicio

Base: `http://localhost:8080` · Formato JSON.

| Método | Ruta | Respuestas |
|---|---|---|
| GET | `/api/contenidos` | 200 lista |
| GET | `/api/contenidos/{id}` | 200 / 404 |
| POST | `/api/contenidos` | 201 con el contenido (id asignado por el servidor) / 400 `{"mensaje": "..."}` |
| PUT | `/api/contenidos/{id}` | 200 / 400 / 404 |
| DELETE | `/api/contenidos/{id}` | 204 / 404 |

Ejemplo de cuerpo (POST/PUT):

```json
{ "titulo": "Pan amasado", "descripcion": "Receta de pan amasado chileno", "tipo": "RECETA",
  "categoria": "HORNEO", "duracion": "40 min", "nivel": "Básico",
  "aprenderas": ["Amasado", "Reposo"], "urlVideo": null }
```

`tipo`: `RECETA | VIDEO | CURSO`. `categoria`: `CHOCOLATERIA, PASTELERIA_VITRINA, HELADERIA, BOLLERIA, MASAS_HOJA, GALLETAS, EMPANADAS, HORNEO`.
La primera ejecución carga 12 contenidos en H2 (`backend/data/`, ignorada por Git). Consola H2: `http://localhost:8080/h2-console`
(JDBC `jdbc:h2:file:./data/mastermartini`, usuario `sa`, sin clave).

### Comportamiento sin servidor
Si el backend no responde, el catálogo muestra los 12 contenidos de respaldo (`ContenidoLocal`) con un aviso y botón **Reintentar**;
agregar, editar y eliminar muestran el mensaje "No se pudo conectar con el servidor" y la app no se cierra.

## 6. Cómo ejecutar

### Backend (JDK 17 o superior)
```bash
cd backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```
Comprobar: `http://localhost:8080/api/contenidos` debe listar 12 contenidos. Puerto 8080 libre.

### App Android
1. Abrir en Android Studio la **carpeta raíz** (donde está `settings.gradle.kts`), esperar la sincronización de Gradle.
2. URL del backend en `gradle.properties` → `backendUrl`:
   - Emulador: `http://10.0.2.2:8080/` (valor por defecto).
   - Teléfono físico: `http://IP_DEL_PC:8080/` (misma red Wi-Fi; permitir el puerto 8080 en el firewall). Después de cambiarla, volver a sincronizar y ejecutar.
3. Ejecutar el módulo `app`. Primer uso: crear cuenta con datos ficticios (RUT `12.345.678-5`, teléfono `+56 9 1234 5678`, clave con 8+ caracteres, letras y números). Elegir **Chef** o **Administrador** para ver la gestión de contenidos.

### Pruebas
```bash
./gradlew testDebugUnitTest          # Android (en Windows: .\gradlew.bat testDebugUnitTest)
cd backend && ./mvnw test            # Backend
```
Reportes HTML: `app/build/reports/tests/testDebugUnitTest/index.html`.

| Suite | Pruebas | Qué cubre |
|---|---|---|
| `ValidadoresTest` | 20 | Reglas de registro/login (RUT, correo, teléfono, clave, etc.) |
| `ValidadorContenidoTest` | 19 | Reglas del formulario de contenidos y enlace de YouTube |
| `ContenidoViewModelTest` | 10 | Carga, respaldo sin servidor, alta/edición/baja con servidor falso, permisos por rol, errores |
| `ContenidoMapperTest` | 7 | JSON del servidor ↔ modelo de la app |
| `PostresViewModelTest` | 6 | Lista, búsqueda, detalle y errores de la API externa |
| `FiltroContenidoTest` | 5 | Búsqueda y filtro por tipo |
| `SeguridadTest` | 4 | Hash SHA-256 de la contraseña |
| `PostreDetalleTest` | 3 | Conversión de la respuesta de TheMealDB |
| `RolTest` | 3 | Permisos por rol |
| Backend: `ContenidoServiceTest` / `ContenidoControllerTest` / contexto | 14 / 9 / 1 | Servicio, respuestas HTTP (200/201/204/400/404) y arranque de Spring con H2 en memoria |

## 7. Generar el APK firmado
1. Crear el KeyStore una vez: `scripts/crear-keystore.bat` (o `.sh`) → genera `mastermartini-release.jks` fuera del repositorio (guardar las claves).
2. Copiar `keystore.properties.example` a `keystore.properties` (raíz) y completar `storePassword` y `keyPassword`.
3. `./gradlew assembleRelease` (o *Build → Generate Signed App Bundle or APK → APK → release*).
4. El APK queda en `app/build/outputs/apk/release/app-release.apk`. Instalarlo en el teléfono y verificar con el backend encendido y `backendUrl` apuntando a la IP del PC.

`keystore.properties` y `*.jks` están en `.gitignore`: **nunca se suben a GitHub**. Si se pierde el KeyStore no se pueden publicar actualizaciones.

## 8. Limitaciones conocidas
- Los endpoints no tienen autenticación; los roles son de demostración y se validan solo en la app.
- `usesCleartextTraffic` está activo para hablar HTTP con el backend local; en producción se usaría HTTPS.
- Existe una sola cuenta local por dispositivo (DataStore).
- Las imágenes de las recetas están en la app (`drawable-nodpi`) y se asocian al contenido por su id; los contenidos nuevos usan el ícono de su tipo.

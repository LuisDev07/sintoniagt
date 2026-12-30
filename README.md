<p align="center"><img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="100" alt="icono de Sintonia GT" /></p>

<h1 align="center">Sintonía GT</h1>



App Android (Kotlin + Jetpack Compose) para escuchar emisoras de radio FM de **Guatemala** por
internet. Abres la app, buscas o tocas una emisora y suena; sin cuenta, sin registro y sin
backend propio.

> **Estado:** MVP funcional y compilando, con distribución por GitHub Releases y aviso de
> actualizaciones. Principio rector: **mínima fricción** — abrir la app, buscar o tocar la
> sintonía que quieres y escuchar.

**Contenido:** [Descargar la app](#descargar-la-app) · [Funcionalidades](#funcionalidades) ·
[Capturas](#capturas) · [Actualizaciones](#actualizaciones) · [Arquitectura](#arquitectura) ·
[Tecnologías](#tecnologías) · [Requisitos](#requisitos) ·
[Compilar y ejecutar](#compilar-y-ejecutar) ·
[De dónde salen las emisoras](#de-dónde-salen-las-emisoras) · [Seguridad](#seguridad) ·
[Estructura del proyecto](#estructura-del-proyecto) · [Guía para modificarla](#guía-para-modificarla) ·
[Pruebas realizadas](#pruebas-realizadas) ·
[Limitaciones y solución de problemas](#limitaciones-y-solución-de-problemas) ·
[Licencia](#licencia)

---

## Descargar la app

El repositorio guarda **solo el código fuente**; el APK firmado se adjunta en cada
[GitHub Release](https://github.com/LuisDev07/SintoniaGT/releases/latest). No se usa AAB ni
Google Play por el momento.

1. Abre la página de [últimas releases](https://github.com/LuisDev07/SintoniaGT/releases/latest)
   y descarga el APK de la versión más reciente (por ejemplo `SintoniaGT-1.2.apk`, ~2.9 MB).
2. En el teléfono permite instalar aplicaciones de fuentes desconocidas para el navegador o el
   gestor de archivos.
3. Abre el APK descargado e instala. Requisitos: **Android 7.0 (API 24) o superior**.

- Cada versión nueva se descarga e instala manualmente desde GitHub Releases (ver
  [Publicar una nueva versión en GitHub Releases](#publicar-una-nueva-versión-en-github-releases)).
- La app instalada comprueba al abrir si hay una versión más nueva y muestra un aviso con el
  botón **Descargar**; nunca instala nada por su cuenta.
- Para verificar que la descarga no se alteró, compara el SHA-256 publicado en la release:
  ```bash
  sha256sum SintoniaGT-1.2.apk
  ```

## Funcionalidades

- **Catálogo de Guatemala:** lista de emisoras del país obtenida de la API pública de
  Radio-Browser (≈91 emisoras) más un **catálogo local curado** con emisoras que faltan en
  Radio-Browser (**Éxitos 90.9 FM** y **Galaxia La Picosa 88.5 FM**), con logo real y respaldo
  con las iniciales si la imagen falla.
- **Búsqueda local:** filtra por nombre, frecuencia, género (`tags`) o departamento, sin
  distinguir mayúsculas ni acentos.
- **Favoritas primero:** corazón en cada tarjeta y en el reproductor; las favoritas se guardan
  solo en el dispositivo (DataStore) y aparecen en su propia sección al inicio de la lista.
- **Reproductor:** logo, nombre, géneros, corazón, estado (`EN VIVO`, `Cargando…`, `En pausa`),
  botón grande ▶/⏸ y mensaje de error con **Reintentar** si el stream falla. Al tocar una
  emisora se abre y **empieza a sonar automáticamente**.
- **Reproducción en segundo plano:** servicio en primer plano (`MediaSessionService`) con
  notificación y controles; el audio sigue al salir de la app, con la pantalla apagada y al
  cambiar de app. Se pausa al desconectar los audífonos y respeta el foco de audio.
- **Botón «subir al inicio»:** aparece al bajar unas 4 tarjetas y devuelve la lista arriba con
  animación.
- **Aviso de actualización:** al abrir la app consulta `versiones.json` en GitHub y, si hay una
  versión más nueva, muestra un aviso con un botón que abre la página de descarga en el
  navegador. Sin conexión o si el archivo no existe, no muestra nada.
- **Sin conexión:** si la API falla, se usa la última lista guardada en caché; las emisoras
  curadas locales siempre están presentes aunque no haya red ni caché.
- **Tema claro/oscuro** automático según el sistema, con paleta fija de la app (sin Material You).
- **Sin extras:** no hay filtros avanzados, mini-reproductor, ajustes, cuentas ni anuncios.

## Capturas

<table>
  <tr>
    <td align="center"><img src="docs/capturas/01-lista.png" width="230" alt="Lista de emisoras con favoritas primero" /><br /><sub>Lista y favoritas</sub></td>
    <td align="center"><img src="docs/capturas/02-busqueda.png" width="230" alt="Búsqueda de emisora" /><br /><sub>Búsqueda</sub></td>
    <td align="center"><img src="docs/capturas/03-reproductor.png" width="230" alt="Pantalla del reproductor en vivo" /><br /><sub>Reproductor</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/capturas/04-subir-inicio.png" width="230" alt="Botón flotante para subir al inicio de la lista" /><br /><sub>Botón «subir al inicio»</sub></td>
    <td align="center"><img src="docs/capturas/05-modo-oscuro.png" width="230" alt="Lista en modo oscuro" /><br /><sub>Modo oscuro</sub></td>
    <td align="center"><img src="docs/capturas/06-actualizacion.png" width="230" alt="Aviso de nueva versión disponible al abrir la app" /><br><sub>Aviso de actualización</sub></td>
  </tr>
</table>

*(Capturas tomadas del emulador con el build de depuración actual; la de actualización usó un
`versiones.json` de prueba con la versión 1.1.)*

## Actualizaciones

La app no tiene tienda ni servidor propio: la versión más reciente se publica en el archivo
[`versiones.json`](versiones.json) de la raíz del repositorio:

```json
{
  "versionCode": 3,
  "versionName": "1.2"
}
```

- **Cuándo se comprueba:** al abrir la app (al crear `RadioViewModel`), en segundo plano y sin
  bloquear la lista. Se hace una petición `GET` por HTTPS a
  `https://raw.githubusercontent.com/LuisDev07/SintoniaGT/main/versiones.json` con
  `User-Agent: SintoniaGT/1.0 (Android)` y `Cache-Control: no-cache`.
- **Cómo se compara:** se usa `versionCode` (entero). Solo hay actualización si el de GitHub es
  **mayor** que `BuildConfig.VERSION_CODE`; si es igual o menor, no pasa nada. El `versionName`
  remoto se muestra en el aviso.
- **Qué ve el usuario:** una tarjeta arriba de la lista con «Nueva versión disponible: X.Y» y
  los botones **Descargar** (abre `https://github.com/LuisDev07/SintoniaGT/releases/latest` en
  el navegador) y **Cerrar**. Se puede cerrar hasta la próxima apertura; no es una notificación
  del sistema ni requiere permisos adicionales.
- **Si falla:** sin conexión, timeout, HTTP 404 o JSON inválido se ignora en silencio; la app
  sigue funcionando normal.
- **Configuración:** el usuario, repositorio y rama están en un solo archivo,
  `data/remote/ConfiguracionGitHub.kt`. Si cambias de repo, actualiza también los enlaces de
  este README y de `versiones.json` en la nueva rama.
- **No automático:** la app no descarga ni instala APK por sí sola; el usuario descarga el APK
  desde GitHub Releases y lo instala manualmente. Android siempre pide confirmación.
- **Para publicar una versión nueva:** sigue los pasos de
  [Publicar una nueva versión en GitHub Releases](#publicar-una-nueva-versión-en-github-releases).

## Arquitectura

La app sigue una arquitectura en capas sencilla, con estado unidireccional (`StateFlow`) y el
reproductor aislado en un servicio de Media3.

```
┌──────────────────────────── UI (Jetpack Compose) ────────────────────────────┐
│ MainActivity → AppNavHost                                                    │
│   ├─ ruta "lista"            → EmisorasScreen (búsqueda, favoritas, FAB)     │
│   └─ ruta "reproductor/{id}" → ReproductorScreen (solo recibe el uuid)       │
└───────────────┬───────────────────────────────────────┬──────────────────────┘
                │ catálogo, favoritos, acciones         │ estado + órdenes
                ▼                                       ▼
        RadioViewModel                            PlaybackConnection
                │                                       │ MediaController
                ▼                                       ▼
        RadioRepository                       RadioPlaybackService
     ┌──────────┼────────────┬──────────────┐ (MediaSessionService + ExoPlayer
     ▼          ▼            ▼              ▼  + RadioMediaSourceFactory)
  RadioApi  CatalogoCache  CatalogoCurado  FavoritosDataStore      │
 (Retrofit) (JSON en       Local (raw)    (DataStore Preferences) ▼
     │       filesDir)          │                             stream de audio
     ▼                          ▼
Radio-Browser API     res/raw/emisoras_locales.json
```

- **UI:** `MainActivity` pide el permiso de notificaciones (Android 13+), crea la conexión con el
  reproductor y monta `AppNavHost`. La lista y el reproductor comparten un único
  `RadioViewModel` (de alcance de Activity, creado con su factory manual).
- **Estado:** `RadioViewModel` expone `catalogo`, `cargando`, `errorCarga`, `favoritos` y
  `actualizacion` como `StateFlow`; las pantallas los consumen con
  `collectAsStateWithLifecycle()`.
- **Datos:** `RadioRepository` consulta la API y combina el resultado con el catálogo local
  curado (`res/raw/emisoras_locales.json`, leído por `CatalogoCuradoLocal`); si la API falla o
  vuelve vacía, usa la caché (`filesDir/catalogo_gt.json`) y también le suma las curadas. En
  todos los casos valida y mapea las URLs antes de entregarlas a la UI, y de-duplica por
  `stationuuid`. Los favoritos viven en DataStore (`favoritos_sintonia_gt`).
- **Actualizaciones:** `RadioViewModel` también llama a `VersionesRepository`, que consulta
  `versiones.json` por HTTPS con OkHttp y lo interpreta con Gson. El resultado (una
  `Actualizacion` o nada) se expone como `StateFlow`; `AppNavHost` lo pasa a `EmisorasScreen`,
  que muestra `AvisoActualizacion`. El botón **Descargar** abre la URL fija de GitHub Releases
  con `LocalUriHandler`.
- **Audio:** la UI nunca crea un `ExoPlayer`. `PlaybackConnection` mantiene un
  `MediaController` y traduce el estado del reproductor a `PlaybackUiState`; el `ExoPlayer` real
  vive en `RadioPlaybackService`. Al tocar una tarjeta se llama a `playback.reproducir(emisora)`
  y luego se navega a `reproductor/{uuid}`. El servicio usa `RadioMediaSourceFactory` para
  elegir `HlsMediaSource` en los streams `.m3u8` y limpiar las marcas `EXT-X-CONTENT-STEERING`
  de los manifiestos HLS de Chapin Radio (ver [Limitaciones](#limitaciones-y-solución-de-problemas)).
- **Servicio:** `RadioPlaybackService` es un `MediaSessionService` en primer plano; configura
  atributos de audio con foco automático, pausa al desconectar audífonos y `WAKE_MODE_NETWORK`.
  Al quitar la tarea reciente (`onTaskRemoved`) sigue sonando si había reproducción activa.
- **Navegación:** dos rutas: `lista` y `reproductor/{id}`. Solo se pasa el `stationuuid`; la
  pantalla del reproductor resuelve la emisora desde el catálogo del ViewModel.

## Tecnologías

| Área | Librería / herramienta | Versión |
|---|---|---|
| Lenguaje | Kotlin (plugin Compose) | 2.5.0 |
| UI | Jetpack Compose (BOM) + Material 3 | BOM 2026.02.01 |
| Iconos | `androidx.compose.material:material-icons-core` | 1.7.8 |
| Navegación | Navigation Compose | 2.10.2 |
| Ciclo de vida / estado | Lifecycle Runtime KTX, Runtime Compose, ViewModel Compose | 2.11.1 |
| Red | Retrofit + converter-gson (OkHttp transitivo) | 3.0.0 |
| Persistencia local | DataStore Preferences | 1.3.0 |
| Audio | Media3 ExoPlayer, Media3 Session, Media3 HLS | 1.11.2 |
| Imágenes | Coil 3 (`coil-compose`, `coil-network-okhttp`) | 3.7.0 |
| Build | Android Gradle Plugin · Gradle | 9.5.3 · 9.6.0 |
| SDK | `compileSdk` 37.1 · `targetSdk` 37 · `minSdk` 24 | — |

Notas sobre versiones:

- **Kotlin 2.5.0:** las versiones actuales de Compose y Coil traen `kotlin-stdlib` 2.5.0; con un
  compilador anterior la compilación falla con *«Class 'kotlin.Unit' was compiled with an
  incompatible version of Kotlin»*. AGP 9.5.3 usa Kotlin integrado; no se aplica el plugin
  `org.jetbrains.kotlin.android`.
- **`compileSdk` 37.1:** varias dependencias (p. ej. Coil 3.7) exigen compilar contra API 37.1 o
  superior. En `app/build.gradle.kts` está como
  `compileSdk { version = release(37) { minorApiLevel = 1 } }`.
- Las versiones se declaran en `gradle/libs.versions.toml`; para actualizar, cambia ahí.

## Requisitos

- **Android Studio** reciente con soporte para AGP 9.5.3 (incluye el JDK necesario; Gradle 9
  requiere JDK 17 o superior).
- **Android SDK Platform 37.1** instalada en `$ANDROID_HOME/platforms/android-37.1`.
  - Si solo tienes `android-37.0`, la compilación falla en `checkDebugAarMetadata` con un
    mensaje del tipo *«Dependency '…' requires libraries and applications that depend on it to
    compile against version 37.1 or later of the Android APIs»*.
  - Instálala desde **SDK Manager → SDK Platforms → Android SDK Platform 37.1**, o descargando
    `https://dl.google.com/android/repository/platform-37.1_r01.zip` y descomprimiéndolo dentro
    de `$ANDROID_HOME/platforms/` (debe quedar la carpeta `android-37.1/`).
- **Dispositivo o emulador** con Android 7.0 (API 24) o superior.

## Compilar y ejecutar

1. Abre la carpeta `SintoniaGT` en Android Studio y deja que sincronice Gradle (la primera vez
   descarga dependencias). Android Studio crea `local.properties` con la ruta del SDK; ese
   archivo es local y no se versiona.
2. Ejecuta la configuración `app` con ▶ o usa la terminal:

```bash
./gradlew assembleDebug         # genera el APK de depuración
./gradlew installDebug          # compila e instala en el dispositivo/emulador conectado
./gradlew lintDebug             # análisis estático (Android Lint)
./gradlew test                  # tests unitarios locales
./gradlew connectedDebugAndroidTest  # tests instrumentados (requiere dispositivo/emulador)
```

- **APK de depuración:** `app/build/outputs/apk/debug/app-debug.apk`.
- **Instalar manualmente:** `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
- En Windows usa `gradlew.bat`.
- Al abrir la app en Android 13 o superior se pide el permiso de **notificaciones**; si se
  rechaza, la radio suena igual, solo no se muestra la notificación del reproductor.
- **Importante:** el APK de depuración va firmado con la clave de *debug* y es solo para
  pruebas. No lo distribuyas públicamente (ver [Seguridad](#seguridad)).

### Compilar release (APK firmado para GitHub Releases)

El proyecto está configurado para firmar el release con una keystore propia. El
`applicationId` es **`com.sintoniagt.app`** y la distribución es únicamente por GitHub Releases
(no se genera AAB ni se publica en Play Store por el momento).

```bash
./gradlew assembleRelease   # APK release firmado y optimizado con R8
```

- **APK firmado:** `app/build/outputs/apk/release/app-release.apk` (~2.9 MB). Es el archivo
  instalable; al adjuntarlo a una release se renombra a `SintoniaGT-<versión>.apk`.
- **Verificar la firma:**
  ```bash
  $ANDROID_HOME/build-tools/<versión>/apksigner verify --verbose --print-certs \
    app/build/outputs/apk/release/app-release.apk
  ```
- **Instalar el release en un dispositivo:** el APK release y el debug tienen firmas
  distintas, aunque compartan `applicationId`; si tienes instalado el debug, primero
  `adb uninstall com.sintoniagt.app` (borra los favoritos locales) y luego
  `adb install app/build/outputs/apk/release/app-release.apk`.
- **Keystore y credenciales:** en esta máquina están en `~/keystores/sintoniagt-release.jks`
  y `keystore.properties` (raíz del proyecto, ignorado por git). **No se versionan ni se
  comparten**; guarda copia de seguridad de ambos y de las contraseñas. Si pierdes la
  keystore, los usuarios tendrán que desinstalar la app para instalar una versión nueva (y
  pierden sus favoritos locales), porque Android rechaza actualizar con otra firma.
- **Si clonas el proyecto sin `keystore.properties`:** el release se genera sin firmar. Para
  firmar con tu propia clave:
  1. Crea la keystore:
     ```bash
     keytool -genkeypair -v -keystore ~/keystores/sintoniagt-release.jks \
       -storetype PKCS12 -alias sintoniagt -keyalg RSA -keysize 2048 -validity 10000
     ```
  2. Crea `keystore.properties` en la raíz (no se sube al repo):
     ```properties
     storeFile=/ruta/a/sintoniagt-release.jks
     storePassword=...
     keyAlias=sintoniagt
     keyPassword=...
     ```
- **R8:** el release usa `optimization { enable = true }`. No agregues
  `packageScope = setOf("kotlin.**", ...)` sin probarlo en dispositivo: en esta combinación
  (Kotlin 2.5, OkHttp de Retrofit 3) R8 rompió OkHttp con un `IllegalAccessError`. Si tocas
  la optimización, prueba siempre el APK release.

### Publicar una nueva versión en GitHub Releases

El repositorio solo contiene código fuente y documentación; **nunca subas APK, AAB ni la
keystore**. Cada versión se publica como un GitHub Release con su APK adjunto.

**Primera publicación (v1.0):**

1. Crea el repositorio público `LuisDev07/SintoniaGT` en GitHub (o cambia
   `data/remote/ConfiguracionGitHub.kt` y estos enlaces si usas otro).
2. Sube el código a la rama `main`.
3. Entra en **Releases → Draft a new release**, crea la etiqueta `v1.0` y adjunta
   `SintoniaGT-1.0.apk` (copia renombrada de `app/build/outputs/apk/release/app-release.apk`).
4. Publica la release. Deja `versiones.json` con `versionCode = 1` y `versionName = "1.0"`:
   quien instale la 1.0 no verá aviso.

**Actualizaciones posteriores (por ejemplo 1.1):**

1. Sube `versionCode` (debe ser mayor, p. ej. `2`) y `versionName` (`"1.1"`) en
   `app/build.gradle.kts`.
2. Compila y verifica el APK:
   ```bash
   ./gradlew assembleRelease
   $ANDROID_HOME/build-tools/<versión>/apksigner verify --verbose \
     app/build/outputs/apk/release/app-release.apk
   cp app/build/outputs/apk/release/app-release.apk SintoniaGT-1.1.apk
   sha256sum SintoniaGT-1.1.apk
   ```
3. Haz commit y push del código a `main` (todavía con `versiones.json` en la versión
   anterior).
4. Crea y publica el GitHub Release `v1.1` con el APK `SintoniaGT-1.1.apk` adjunto. Copia el
   SHA-256 en las notas de la release.
5. Por último actualiza `versiones.json` en `main` a `{"versionCode": 2, "versionName": "1.1"}`,
   haz commit y push. Desde ese momento las apps 1.0 instaladas verán el aviso al abrirse y el
   botón **Descargar** las llevará a la release `v1.1`.

> El paso 5 va **después** de publicar la release para que el aviso nunca apunte a una
> descarga que aún no existe.

- Los usuarios actualizan descargando e instalando el APK encima del anterior. Android conserva
  los favoritos si la firma (misma keystore), el `applicationId` y el `versionCode` son
  compatibles (el nuevo debe ser mayor).
- `versiones.json` no debe quedar con una versión mayor que la última release publicada.

## De dónde salen las emisoras

Toda la información del catálogo viene de **[Radio-Browser](https://www.radio-browser.info/)**, una
base de datos pública y colaborativa de emisoras de radio. **No requiere API key ni registro** y
la app no tiene servidor propio.

- **Endpoint:**

  ```http
  GET https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/GT?hidebroken=true&order=votes&reverse=true&limit=100
  User-Agent: SintoniaGT/1.0 (Android)
  ```

  - `bycountrycodeexact/GT`: solo emisoras de Guatemala (no hay selector de países).
  - `hidebroken=true`: excluye las marcadas como caídas.
  - `order=votes&reverse=true&limit=100`: las más votadas primero, hasta 100.
  - El header `User-Agent` es obligatorio para Radio-Browser e identifica a la app.
  - En código: `data/remote/RetrofitProvider.kt` (cliente OkHttp + Retrofit) y
    `data/remote/RadioApi.kt` (parámetros por defecto).

- **Respuesta:** un arreglo JSON. Los campos que se usan (`data/remote/RadioDtos.kt`):

  | Campo JSON | Uso en la app |
  |---|---|
  | `stationuuid` | Identificador único (`uuid`), clave de la lista y de favoritos |
  | `name` | Nombre de la emisora (`nombre`) |
  | `url_resolved` | URL del stream (`urlStream`) |
  | `favicon` | URL del logo (`logoUrl`, solo se acepta HTTPS) |
  | `tags` | Géneros separados por coma (`tags`) |
  | `state` | Departamento (`departamento`) |
  | `votes` | Votos, usados para ordenar (`votos`) |
  | `codec`, `bitrate` | Se guardan en el modelo (`codec`, `bitrate`) |

  Al día de la última verificación la API devolvía ~91 emisoras de Guatemala (90 activas), con
  streams MP3, AAC, AAC+ y HLS; 10 de ellas transmiten por `http://` en 8 hosts distintos.

- **Otras peticiones que hace la app:** los streams de audio (ExoPlayer), los logos (Coil) y,
  al abrir la app, una consulta a `raw.githubusercontent.com` para leer `versiones.json`
  (actualizaciones). No hay analítica, anuncios, telemetría ni backend propio.
- **Caché offline:** cada respuesta correcta se guarda como JSON en `filesDir/catalogo_gt.json`
  (`data/local/CatalogoCache.kt`). Si la API falla o no hay red, se muestra la última lista
  guardada; si tampoco hay caché, se muestra un error con **Reintentar**.
- **Catálogo local curado:** algunas emisoras guatemaltecas no están en Radio-Browser o su
  stream no aparece allí. Para no depender de la API se incluye
  `res/raw/emisoras_locales.json`, leído por `data/local/CatalogoCuradoLocal.kt` y combinado en
  `RadioRepository` **antes** que la API y la caché (las curadas siempre están disponibles,
  incluso sin internet):

  | Emisora | UUID | Stream | Logo |
  |---|---|---|---|
  | Éxitos 90.9 FM (Central de Radio / Radio Chapín) | `local-gt-exitos-909` | `https://ddycmnicl95kp.cloudfront.net/live/yff15vi5xsxi/master.m3u8` | `https://static.mytuner.mobi/media/tvos_radios/323/exitos-909-fm.a58d53e4.png` |
  | Galaxia La Picosa 88.5 FM (Central de Radio / Grupo Radial El Tajín) | `local-gt-galaxia-885` | `https://ddycmnicl95kp.cloudfront.net/live/3r10218cqvb6/master.m3u8` | `https://static.mytuner.mobi/media/tvos_radios/289/galaxia-la-picosa-fm.a9e72810.png` |

  - Los dos streams son **HLS (`master.m3u8`) por HTTPS** del CDN de Chapin Radio; Media3 los
    reproduce con el módulo `media3-exoplayer-hls` y `RadioMediaSourceFactory`.
  - El JSON usa los mismos campos que `EmisoraDto` (`stationuuid`, `name`, `url`,
    `url_resolved`, `favicon`, `tags`, `state`, `votes`, `codec`). Al agregar una emisora
    curada, usa un `stationuuid` único (por ejemplo `local-gt-...`), un stream `http(s)` y un
    logo `https`; la app aplica las mismas validaciones que a la API y descarta duplicados.
  - Para editar el catálogo curado solo hay que modificar `res/raw/emisoras_locales.json` y
    reconstruir la app; no requiere tocar Kotlin ni permisos.
- **Datos de terceros:** Radio-Browser es colaborativa; cualquier emisora o URL puede cambiar.
  La app valida las URLs antes de usarlas (ver [Seguridad](#seguridad)).

## Seguridad

La app no maneja cuentas, contraseñas, pagos ni datos personales; el riesgo está en **lo que
confía** (respuestas de terceros, streams, logos) y en **los componentes que expone**. Se aplicó
seguridad proporcional, sin mecanismos innecesarios:

- **Red — HTTPS por defecto (`res/xml/network_security_config.xml`):**
  - `cleartextTrafficPermitted="false"` en la configuración base y
    `android:usesCleartextTraffic="false"` en el manifest: catálogo, logos y cualquier otro
    tráfico deben ir por HTTPS.
  - Única excepción: se permite `http://` **solo** para los 9 hosts donde Radio-Browser publica
    streams guatemaltecos sin HTTPS: `dreamsiteradiocp.com`, `juventudpalabramiel.org`,
    `play10.tikast.com`, `radio.produccionescasaverde.com`, `radiolatina.live`,
    `stream-283.surfernetwork.com`, `stream-288.surfernetwork.com`, `stream.zeno.fm`
    y `uk3freenew.listen2myradio.com`.
  - **Si agregas una emisora `http://` en otro host, no sonará hasta añadir ese dominio a
    `network_security_config.xml`.**
  - `stream-288.surfernetwork.com` se agregó porque `Radio Punto 90.5` redirige desde
    `stream.zeno.fm` a este host y sin él fallaba con "no se puede reproducir esta emisora".
- **Validación de URLs (`data/repository/RadioRepository.kt`):**
  - Se parsea cada URL y se exige un esquema permitido y un host no vacío.
  - **Streams:** solo `http` o `https`; si no, se descarta la emisora.
  - **Logos:** solo `https`; si viene por `http` u otro esquema se ignora y la interfaz muestra
    las iniciales de la emisora.
  - La validación se aplica tanto a la respuesta de la API como al catálogo en caché y al
    catálogo curado local.
- **Control de la sesión de audio (`radio/RadioPlaybackService.kt`):**
  - El servicio está `exported="true"` para que puedan conectarse los controles del sistema
    (notificación, Bluetooth, Android Auto, Asistente).
  - Su `MediaSession.Callback` sobrescribe `onConnectAsync` y **rechaza** a cualquier
    controlador con `ControllerInfo.isTrusted == false`: otra app cualquiera del teléfono no
    puede leer ni controlar la sesión.
  - Los controladores de confianza (la propia app, el sistema y apps con permisos de control
    multimedia) reciben los comandos por defecto.
- **Copias de seguridad (`res/xml/backup_rules.xml` y `res/xml/data_extraction_rules.xml`):**
  - Solo se respalda/transfiere `datastore/favoritos_sintonia_gt.preferences_pb` (los
    favoritos). La caché `catalogo_gt.json` queda fuera.
  - Si cambias el nombre del DataStore o agregas datos sensibles, actualiza estas reglas.
- **Permisos mínimos:** `INTERNET`, `WAKE_LOCK`, `FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK` y `POST_NOTIFICATIONS` (se pide en tiempo de ejecución en
  Android 13+). No se pide almacenamiento, ubicación, cámara, contactos ni nada más.
- **Comprobación de actualizaciones:** solo hace una petición `GET` por HTTPS a
  `raw.githubusercontent.com` para leer `versiones.json`; no envía datos del usuario. El JSON
  solo aporta `versionCode` (entero) y `versionName` (texto), y se ignora si es inválido. La
  URL de descarga no viene del JSON: es una constante HTTPS de `github.com` en
  `ConfiguracionGitHub.kt`; el navegador la abre y el usuario decide si descarga e instala el
  APK. No se agregaron permisos ni descarga/instalación automática.
- **Riesgos aceptados a propósito:** `http://` para los 9 hosts de streams permitidos (sin él
  esas emisoras no se pueden oír), dependencias y decodificadores de terceros (Media3, OkHttp,
  Coil; se mitiga manteniéndolos actualizados) y la calidad de los datos de Radio-Browser y del
  catálogo curado local.
- **Lo que se dejó fuera por no aportar a este modelo de amenaza:** certificate pinning, cifrado
  de favoritos, ofuscación como seguridad, `FLAG_SECURE`, detección de root.
- **Distribución:** usa el APK release firmado (adjunto en GitHub Releases); no compartas el
  APK de depuración. No se usa AAB ni Play Store por el momento. La keystore y sus contraseñas
  son locales y no se versionan; si se pierde, no se pueden publicar actualizaciones que
  conserven los favoritos de los usuarios.

## Estructura del proyecto

```
SintoniaGT/
├── README.md                     # este archivo
├── LICENSE                       # licencia MIT
├── AGENTS.md                     # guía completa del proyecto (paleta, roadmap, convenciones)
├── versiones.json                # última versión publicada; la app lo consulta al abrir
├── docs/
│   ├── capturas/                 # capturas del README (01-lista … 06-actualizacion)
│   └── icono/sintoniagt.svg      # fuente vectorial del ícono de la app (radio retro)
├── gradle/libs.versions.toml     # catálogo de versiones y dependencias
├── gradle/wrapper/               # Gradle Wrapper 9.6.0
├── build.gradle.kts              # build raíz
├── settings.gradle.kts           # módulos y repositorios
└── app/
    ├── build.gradle.kts          # configuración Android y dependencias de la app
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/
        │   │   ├── drawable/
        │   │   │   ├── ic_launcher_background.xml  # fondo adaptable: bandera de Guatemala (azul-blanco-azul vertical)
        │   │   │   └── ic_launcher_monochrome.xml  # silueta de la radio para el ícono temático (Android 13+)
        │   │   ├── raw/
        │   │   │   └── emisoras_locales.json    # catálogo curado: Éxitos 90.9 FM y Galaxia La Picosa 88.5 FM
        │   │   ├── values/       # strings.xml (app_name), themes.xml, colors.xml
        │   │   ├── xml/
        │   │   │   ├── network_security_config.xml
        │   │   │   ├── backup_rules.xml
        │   │   │   └── data_extraction_rules.xml
        │   │   └── mipmap-*/     # ícono adaptable (anydpi-v26), foreground por densidad y legado webp
        │   └── java/com/sintoniagt/app/
        │       ├── MainActivity.kt              # edge-to-edge, permiso de notificaciones, arranque
        │       ├── radio/
        │       │   ├── RadioPlaybackService.kt  # MediaSessionService + ExoPlayer + callback de conexión
        │       │   ├── PlaybackConnection.kt    # MediaController → StateFlow<PlaybackUiState>
        │       │   └── RadioMediaSourceFactory.kt # HlsMediaSource + parser que limpia content steering
        │       ├── data/
        │       │   ├── model/
        │       │   │   ├── Emisora.kt           # modelo de UI (iniciales, detalle)
        │       │   │   └── Actualizacion.kt     # versión nueva disponible en GitHub
        │       │   ├── remote/
        │       │   │   ├── RadioApi.kt          # GET bycountrycodeexact/GT
        │       │   │   ├── RadioDtos.kt         # EmisoraDto (Gson) y aEmisora()
        │       │   │   ├── RetrofitProvider.kt  # OkHttp + User-Agent + Retrofit
        │       │   │   ├── ConfiguracionGitHub.kt # usuario, repo, rama y URLs de versiones/Release
        │       │   │   └── VersionesDtos.kt     # VersionRemotaDto (Gson) de versiones.json
        │       │   ├── local/
        │       │   │   ├── FavoritosDataStore.kt # favoritos en DataStore Preferences
        │       │   │   ├── CatalogoCache.kt      # caché JSON en filesDir
        │       │   │   └── CatalogoCuradoLocal.kt # lee res/raw/emisoras_locales.json
        │       │   └── repository/
        │       │       ├── RadioRepository.kt   # API/caché, validación de URLs, favoritos
        │       │       └── VersionesRepository.kt # consulta versiones.json y compara versionCode
        │       ├── viewmodel/RadioViewModel.kt  # catálogo, carga, favoritos, actualización, factory
        │       └── ui/
        │           ├── theme/                   # Color.kt, Theme.kt, Type.kt
        │           ├── navigation/AppNavHost.kt # rutas "lista" y "reproductor/{id}"
        │           ├── screens/
        │           │   ├── EmisorasScreen.kt
        │           │   └── ReproductorScreen.kt
        │           └── components/
        │               ├── LogoEmisora.kt       # AsyncImage (Coil) + iniciales
        │               ├── BotonFavorito.kt     # corazón activo/inactivo
        │               ├── AvisoActualizacion.kt # tarjeta de nueva versión con Descargar/Cerrar
        │               └── EmisoraCard.kt       # tarjeta con estado En vivo/Cargando…
        ├── test/                 # VersionesRepositoryTest, CatalogoCuradoLocalTest,
        │                         # RadioMediaSourceFactoryTest + plantilla
        └── androidTest/          # test instrumentado de plantilla
```

## Guía para modificarla

- **Cambiar colores o tema:** `ui/theme/Color.kt` y `ui/theme/Theme.kt`. La paleta es fija
  (`dynamicColor = false`) y sigue el modo claro/oscuro del sistema. Los colores fuera del
  `ColorScheme` (corazón activo/inactivo y puntito «en vivo») se leen con `colorFavorito()`,
  `colorFavoritoInactivo()` y `colorEnVivo()`.
- **Cambiar el ícono:** la fuente vectorial es `docs/icono/sintoniagt.svg` (radio retro sobre
  fondo transparente). El ícono adaptable está en `res/mipmap-anydpi-v26/ic_launcher.xml` y
  `ic_launcher_round.xml`:
  - **Fondo:** `res/drawable/ic_launcher_background.xml`, un vector con la bandera de Guatemala
    en franjas verticales azul cielo (`#4997D0`) - blanco - azul cielo. Las franjas se
    reparten en tercios sobre los 72 dp visibles del icono adaptable (el azul continúa hacia el
    sangrado exterior) para que bajo la máscara se vean tres bandas iguales.
  - **Frente:** `res/mipmap-*/ic_launcher_foreground.png` (108, 162, 216, 324 y 432 px). La
    radio ocupa 47 dp del lienzo de 108 dp, centrada, para que la antena y las patas no se
    corten con las máscaras circulares.
  - **Monocromo:** `res/drawable/ic_launcher_monochrome.xml`, un vector de línea blanca que
    Android 13+ tiñe con el tema (con ícono temático activo el sistema ignora el fondo). Si no
    quieres ícono temático, puedes quitar la etiqueta `<monochrome>` de los dos XML adaptables.
  - **Legado (Android 7):** `res/mipmap-*/ic_launcher.webp` (cuadrado redondeado) y
    `ic_launcher_round.webp` (redondo), con la misma bandera de fondo y la radio centrada.
  - Para reemplazarlo por otro logo: usa **New → Image Asset** en Android Studio o regenera
    los PNG/webp a partir del SVG manteniendo ese mismo margen. Si el logo tiene fondo
    transparente y es cuadrado, el proceso es directo.
- **Cambiar repositorio de GitHub o el aviso de actualización:** edita
  `data/remote/ConfiguracionGitHub.kt` (`USUARIO`, `REPOSITORIO`, `RAMA`); de ahí salen la URL
  de `versiones.json` y la de GitHub Releases. El formato del archivo y el flujo están en
  [Actualizaciones](#actualizaciones). El aviso es `ui/components/AvisoActualizacion.kt`; el
  estado `actualizacion` vive en `RadioViewModel` y la comprobación en `VersionesRepository`.
  Si cambias de repo, actualiza también los enlaces de este README.
- **Cambiar textos:** `app_name` está en `res/values/strings.xml`; el resto de textos de la UI
  están escritos directamente en español dentro de los composables (`ui/screens/` y
  `ui/components/`). Si agregas otro idioma, conviene moverlos a `strings.xml`.
- **Agregar una emisora `http://`:** añade su host a `res/xml/network_security_config.xml`
  dentro del `<domain-config cleartextTrafficPermitted="true">`. Los logos solo se cargan por
  HTTPS; si el logo viene por `http`, se mostrarán las iniciales.
- **Cambiar la consulta a Radio-Browser:** `data/remote/RadioApi.kt` (parámetros) y
  `data/remote/RadioDtos.kt` (campos y mapeo). Si agregas campos, actualiza `Emisora.kt`.
- **Agregar o cambiar una pantalla:** crea el composable en `ui/screens/` y registra la ruta en
  `ui/navigation/AppNavHost.kt`. Para una pantalla que dependa de más estado, expón ese estado
  desde `RadioViewModel` (un solo ViewModel compartido por Activity).
- **Tocar el reproductor:** la UI solo debe hablar con `PlaybackConnection` (`reproducir`,
  `alternarPlayPause`, `reintentar`, `estado`). El `ExoPlayer` y la sesión viven en
  `RadioPlaybackService`; no crees un `ExoPlayer` en la UI. El reproductor usa
  `RadioMediaSourceFactory` para soportar HLS; su parser elimina `EXT-X-CONTENT-STEERING` y
  `PATHWAY-ID` de los manifiestos antes de pasarlos al parser de Media3.
- **Agregar o cambiar emisoras curadas:** edita `res/raw/emisoras_locales.json` con los campos
  de `EmisoraDto` (`stationuuid` único, `name`, `url`, `url_resolved`, `favicon`, `tags`,
  `state`, `votes`, `codec`). Usa stream `http(s)` y logo `https`; si el stream es HLS `.m3u8`
  ya se reproduce con Media3. No hace falta tocar `RadioRepository` ni el ViewModel.
- **Favoritos:** siempre a través de `FavoritosDataStore`. Si cambias el nombre del DataStore
  (`favoritos_sintonia_gt`), actualiza también las rutas de `backup_rules.xml` y
  `data_extraction_rules.xml`.
- **Íconos:** solo se usa `material-icons-core`; íconos que no estén ahí (como la pausa,
  `IconoPausa`) se definen como `ImageVector` propio en `ReproductorScreen.kt`.
- **Dependencias:** agrega o actualiza versiones en `gradle/libs.versions.toml` y enlázalas en
  `app/build.gradle.kts`. Mantén Media3, OkHttp y Coil al día: son las librerías que procesan
  datos de terceros (streams, JSON, imágenes).
- **Pruebas:** `VersionesRepositoryTest` cubre la comparación de versiones (mayor, igual, menor,
  JSON inválido/incompleto, HTTP 404 y sin conexión); `CatalogoCuradoLocalTest` valida la
  lectura del JSON curado y el catálogo incluido en la app; `RadioMediaSourceFactoryTest`
  comprueba la limpieza de `EXT-X-CONTENT-STEERING`. Ejecútalas con
  `./gradlew testDebugUnitTest`; los tests instrumentados, con
  `./gradlew connectedDebugAndroidTest`.
- **Ideas futuras:** están listadas en la sección 7 de `AGENTS.md` (temporizador de apagado,
  ecualizador, widget, Android Auto, etc.). No forman parte del MVP.

## Pruebas realizadas

Verificado el 27/12/2026 en el emulador `emulator-5554` (AVD Medium Phone, API 37) con los
builds de depuración y release:

- La lista carga desde Radio-Browser (~91 emisoras de GT) con logos reales y respaldo de
  iniciales cuando el logo falta o falla.
- Búsqueda: `kiss` filtra a «Kiss FM 97.7».
- Tocar una emisora abre el reproductor y reproduce automáticamente (`state=PLAYING` en
  MediaSession), mostrando «EN VIVO».
- Corazón en tarjeta y reproductor: la emisora pasa a la sección **Favoritas**, se resalta la
  tarjeta que está sonando y los favoritos persisten tras forzar el cierre y reabrir la app.
- Botón atrás: vuelve a la lista y el audio sigue sonando.
- Botón «subir al inicio»: aparece tras bajar varias tarjetas, sube con animación y se oculta.
- `KEYCODE_MEDIA_PAUSE` / `KEYCODE_MEDIA_PLAY` pausan y reanudan desde controles multimedia.
- HOME y pantalla apagada (`KEYCODE_SLEEP`): sigue `PLAYING`, servicio en primer plano
  (`isForeground=true`, tipo `mediaPlayback`) y notificación MediaStyle visible.
- Modo oscuro (`cmd uimode night yes`): aplica la paleta oscura correctamente.
- Ícono de la app: se genera el ícono adaptable con la radio centrada y respaldo legado; se
  verificó en el launcher (máscara circular) y en la ficha de la app del emulador. El vector
  monocromo se renderizó con una prueba de instrumentación temporal (1 test, 0 fallos; la
  prueba se borró después). Desde el 29/12/2026 el fondo es la bandera de Guatemala
  (azul-blanco-azul vertical) y los íconos legados `.webp` se regeneraron con la bandera; el
  release firmado instalado conserva datos y muestra el nuevo ícono en la ficha de la app.
- Seguridad de red: se comprobó con una prueba de instrumentación temporal que el texto plano
  está permitido para los hosts de streams `http` permitidos y bloqueado para dominios
  arbitrarios y para la API de Radio-Browser. La emisora `http://` «Radio 107 Exito - 107.1 FM»
  reproduce y la favorita HTTPS «Emisoras Unidas 89.7» también; el callback de controladores
  no afecta a los controles del sistema.
- **Actualizaciones (27/12/2026):** `./gradlew testDebugUnitTest` → 8 tests, 0 fallos (el
  `ExampleUnitTest` de plantilla y 7 de `VersionesRepositoryTest`: versión mayor/igual/menor,
  JSON inválido o incompleto, lectura HTTP con `User-Agent` y `Cache-Control: no-cache`, error
  404 y sin conexión). En el emulador, con un `versiones.json` de prueba servido por HTTPS
  (`versionCode = 2`, `versionName = 1.1`), el build debug muestra «Nueva versión disponible:
  1.1» al abrir, **Descargar** abre Chrome en
  `https://github.com/LuisDev07/SintoniaGT/releases/latest`, **Cerrar** oculta el aviso y con
  modo avión no aparece ni falla. El mismo aviso se verificó en el APK release con R8 activo.
  La captura `docs/capturas/06-actualizacion.png` corresponde a esa prueba. Con la URL real y
  el repositorio aún sin publicar (HTTP 404), el APK release final abre normal, carga la lista
  y no muestra aviso ni errores. `versiones.json` queda en 1.0.
- **APK release (27/12/2026):** `./gradlew assembleRelease` → `BUILD SUCCESSFUL`. El APK
  (`com.sintoniagt.app`, `versionCode=1`, `versionName=1.0`, ~2.9 MB) verifica firma v2 con
  `apksigner`; SHA-256 `a8694ad65f3f8c6386aa031274d3361a327ce0f353695e6f627cc9e60b74d930`.
  Instalado en el emulador con R8 activo: la lista carga desde la API con logos, reproduce
  «Emisoras Unidas 89.7» (HTTPS), `KEYCODE_MEDIA_PAUSE`/`PLAY` responden y el servicio sigue en
  primer plano (`isForeground=true`, tipo `mediaPlayback`) al ir a HOME. Sin excepciones en
  logcat. El AAB se eliminó y ya no se genera; la distribución es solo por GitHub Releases.
  Las pruebas de búsqueda `kiss` → «Kiss FM 97.7», emisora `http://` «Radio 107 Exito - 107.1
  FM» y persistencia de favoritos se hicieron sobre los builds release previos con el mismo
  código de app (solo cambió la comprobación de actualizaciones).
- **Copias locales de APK (fuera del repo):** en `~/AndroidStudioProjects/`:
  `SintoniaGT-1.0.apk` (publicada), `SintoniaGT-1.1.apk` (publicada) y `SintoniaGT-1.2.apk`
  (publicada), cada una con su archivo `.sha256`. La carpeta también conserva
  los archivos originales del ícono.
- **Emisoras curadas y Radio Punto 90.5 (28/12/2026):** `./gradlew testDebugUnitTest
  :app:lintDebug` → 13 tests, 0 fallos (`ExampleUnitTest` 1, `VersionesRepositoryTest` 7,
  `CatalogoCuradoLocalTest` 3, `RadioMediaSourceFactoryTest` 2) y lint sin errores. En el
  emulador, con los builds debug y release firmado con R8:
  - La lista muestra «Éxitos 90.9 FM» y «Galaxia La Picosa 88.5 FM» con logos reales; ambas
    aparecen también al reiniciar la app y reproducen automáticamente (`state=PLAYING` en
    MediaSession, `error=null`), sin errores en logcat. Los streams HLS de CloudFront fallaban
    al inicio en Media3 por `EXT-X-CONTENT-STEERING` («The set of available pathway IDs is
    inconsistent among variant redundant groups»); se corrigió con el parser de
    `RadioMediaSourceFactory`.
  - «Radio Punto 90.5 Guatemala» (redirección `stream.zeno.fm` →
    `stream-288.surfernetwork.com` ya permitida en `network_security_config.xml`) se encuentra
    buscando `Punto` y sigue reproduciendo (`PLAYING`) en debug y en release con R8.
  - `./gradlew assembleRelease` → `BUILD SUCCESSFUL`; `apksigner` confirma firma v2. SHA-256
    del build previo: `2d95a7a0a8165079d20bbde32cfd5ca96e56e65c9876b0bc4a913e5b6633bf40`
    (`versionCode=1`, `versionName=1.0`).
- **Release 1.1 (28/12/2026):** `app/build.gradle.kts` con `versionCode = 2`,
  `versionName = "1.1"`; `./gradlew testDebugUnitTest :app:lintDebug assembleRelease` →
  `BUILD SUCCESSFUL` (13 tests, 0 fallos, lint sin errores). APK de ~2.9 MB, firma v2
  verificada, `versionCode=2`, `versionName=1.1`, SHA-256
  `e84a13fc086a768507ba6cdd4c2e7b0b32d782fc465c6c469dc5f35e72513d95`. Copia local:
  `~/AndroidStudioProjects/SintoniaGT-1.1.apk` y `SintoniaGT-1.1.apk.sha256`. Instalado con
  `adb install -r` sobre la 1.0 en el emulador (actualiza conservando datos): sin aviso de
  actualización mientras `versiones.json` seguía en 1.0; la lista muestra Éxitos 90.9 FM y
  Galaxia La Picosa 88.5 FM, y reproducen Éxitos 90.9, Galaxia La Picosa 88.5 y Radio Punto
  90.5 (`PLAYING`, sin errores en logcat). Tras publicar la release v1.1 se actualizó
  `versiones.json` a `versionCode = 2`, `versionName = "1.1"`; con la app 1.0 instalada en el
  emulador aparece el aviso «Nueva versión disponible: 1.1» al abrir. Al reinstalar la 1.1 el
  aviso desaparece.
- **Release 1.2 (29/12/2026):** `app/build.gradle.kts` con `versionCode = 3`,
  `versionName = "1.2"` y `versiones.json` con los mismos valores;
  `./gradlew testDebugUnitTest :app:lintDebug assembleRelease` → `BUILD SUCCESSFUL` (13 tests,
  0 fallos, lint sin errores). APK de ~2.9 MB, firma v2 verificada, `versionCode=3`,
  `versionName=1.2`, SHA-256
  `09400ab3e94dd4b0f1a3e54d88f96648fdea6f8417827cdcb851601cba5263d4`. Copia local:
  `~/AndroidStudioProjects/SintoniaGT-1.2.apk` y `SintoniaGT-1.2.apk.sha256`. Incluye el ícono
  con la bandera de Guatemala de fondo. Release v1.2 publicada en GitHub con el APK adjunto y
  `versiones.json` en `main` actualizado a `versionCode = 3`, `versionName = "1.2"`.
- `./gradlew :app:lintDebug` termina sin errores (solo avisos informativos).
- `./gradlew assembleDebug` → `BUILD SUCCESSFUL`.

## Limitaciones y solución de problemas

- **`checkDebugAarMetadata` falla pidiendo API 37.1:** instala `android-37.1` (ver
  [Requisitos](#requisitos)). El proyecto está en `compileSdk 37.1`.
- **Error de versión de Kotlin (`kotlin.Unit` con metadata 2.5.0):** mantén Kotlin 2.5.0 en
  `gradle/libs.versions.toml`.
- **Una emisora `http://` no suena:** agrega su host a `network_security_config.xml`.
- **Un logo no aparece:** la app solo acepta logos HTTPS; si no se puede cargar, muestra las
  iniciales. No es un error.
- **«No se pudo reproducir esta emisora»:** el stream de esa emisora no responde o está caído;
  usa **Reintentar** o elige otra. La app no se cierra.
- **Sin red:** se muestra la última lista en caché. Si es la primera ejecución sin internet,
  aparece el error de carga con **Reintentar**.
- **Favoritos:** son locales del dispositivo. Se pueden respaldar/transferir con el sistema
  según las reglas de backup; si desinstalas la app sin respaldo, se pierden.
- **No hay aviso de actualización:** comprueba que exista
  `LuisDev07/SintoniaGT/versiones.json` en la rama `main` del repo público, que su
  `versionCode` sea mayor que el instalado y que el teléfono tenga internet. Si el JSON es
  inválido o GitHub no responde, la app lo ignora a propósito.
- **El aviso no instala la actualización:** solo abre GitHub Releases en el navegador; el
  usuario debe descargar el APK e instalarlo manualmente. Es el comportamiento buscado por
  ahora (no hay actualización automática ni Play Store/AAB).
- **Play Store y AAB:** fuera del alcance por el momento; la distribución es por GitHub
  Releases. El `applicationId` y el `versionCode` ya están listos por si se retoma después.
- **Keystore release:** vive fuera del repo (`~/keystores/sintoniagt-release.jks`) con las
  contraseñas en `keystore.properties` (ignorado). Si se pierde, no se pueden publicar
  actualizaciones que conserven los favoritos; guarda una copia segura.
- **Dependencia de Radio-Browser:** el catálogo es de terceros; si la API cambia o no está
  disponible, la app usa la caché. Las emisoras imperdibles que falten en Radio-Browser se
  agregan al catálogo curado local (`res/raw/emisoras_locales.json`), que siempre está
  disponible; ver [De dónde salen las emisoras](#de-dónde-salen-las-emisoras).
- **Una emisora HLS no reproduce con «The set of available pathway IDs is inconsistent among
  variant redundant groups»:** Media3 rechaza manifiestos con `EXT-X-CONTENT-STEERING` cuyas
  variantes tienen `PATHWAY-ID` distinto (caso de Éxitos 90.9 y Galaxia La Picosa). La app lo
  resuelve con `RadioMediaSourceFactory`, que quita esas marcas antes de parsear; si aparece
  otro proveedor HLS con un manifiesto atípico, revisa ese parser y el logcat de Media3.
  Para probar un `.m3u8` nuevo desde la terminal: `curl -sL <url>` y verifica que devuelva
  `#EXTM3U` y variantes/segmentos accesibles.
- **El ícono de pausa es propio:** no importes `Icons.Filled.Pause` desde `material-icons-core`
  porque no existe en ese artefacto.

## Licencia

El código de esta aplicación se publica bajo la **licencia MIT**. Consulta el archivo
[`LICENSE`](LICENSE). Copyright © 2026 Los autores de Sintonía GT.

- La licencia MIT cubre el **código fuente** de la app. Los **logos, nombres e imágenes de las
  emisoras** pertenecen a cada radio y se muestran únicamente como identificación de la emisora
  dentro de la app.
- Los datos del catálogo provienen de la API pública de [Radio-Browser](https://www.radio-browser.info/),
  que mantiene sus propias condiciones.
- El **ícono de la app** se guarda como fuente en `docs/icono/sintoniagt.svg` y sus derivados
  están en `res/mipmap-*`, `res/drawable/ic_launcher_background.xml` (bandera de Guatemala) y
  `res/drawable/ic_launcher_monochrome.xml`. Si lo reemplazas por uno de terceros, verifica
  que su licencia permita usarlo como ícono de la aplicación.
- Las librerías de terceros (AndroidX, Compose, Media3, Retrofit, OkHttp, Gson, Coil, entre
  otras) conservan sus licencias respectivas.

## Documentación relacionada

- [`AGENTS.md`](AGENTS.md): guía detallada del proyecto para agentes y desarrolladores —paleta
  de colores completa, flujo de usuario, checklist del MVP, convenciones, decisiones de
  seguridad, pruebas y hoja de ruta de ideas futuras—.

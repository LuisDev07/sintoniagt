# AGENTS.md — Sintonía GT

Guía de proyecto y hoja de ruta de **Sintonía GT**, una app Android (Kotlin + Jetpack Compose)
para escuchar emisoras de radio FM de Guatemala por internet.

> Estado: **MVP implementado y compilando**, con distribución por GitHub Releases y aviso de
> actualizaciones al abrir la app. Principio rector: **mínima fricción** — abrir la app, buscar
> o tocar la sintonía que quieres y escuchar. Sin opciones innecesarias.

---

## 1. Contexto del proyecto

- **Nombre de app:** Sintonía GT (visible en el launcher y en `strings.xml`).
- **Nombre de proyecto/carpeta:** `SintoniaGT` (sin tilde, para evitar problemas en rutas).
- **Paquete:** `com.sintoniagt.app` (namespace y `applicationId`).
- **Carpeta:** `~/AndroidStudioProjects/SintoniaGT`.
- **Objetivo:** escuchar emisoras guatemaltecas por streaming, sin cuenta y sin registro.
- **País:** solo Guatemala (ISO `GT`, indicativo `502`). No hay selector de países.
- **Fuente del catálogo:** Radio-Browser API (gratuita, sin API key):
  `GET https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/GT?hidebroken=true&order=votes&reverse=true&limit=100`
  - Header `User-Agent: SintoniaGT/1.0 (...)` obligatorio.
  - ~91 emisoras en la base, 90 activas; MP3, AAC, AAC+ y 2 en HLS; 10 usan `http://`
    (8 hosts, todos permitidos en `res/xml/network_security_config.xml`).
  - Sin API oficial de streams en Guatemala (SIT solo publica concesiones; `datos.gob.gt` no expone radios por API).
  - **Catálogo local curado:** `app/src/main/res/raw/emisoras_locales.json`, leído por
    `data/local/CatalogoCuradoLocal.kt` y combinado en `RadioRepository` antes de la API y la
    caché. Incluye **Éxitos 90.9 FM** (`local-gt-exitos-909`) y **Galaxia La Picosa 88.5 FM**
    (`local-gt-galaxia-885`), dos emisoras de Chapin Radio que no están en Radio-Browser GT.
    Ambas transmiten HLS HTTPS desde `ddycmnicl95kp.cloudfront.net` y sus logos son HTTPS de
    `static.mytuner.mobi`. Las emisoras curadas siempre están presentes, incluso sin red.

## 2. Tipo de proyecto en Android Studio

- **New Project → Phone and Tablet → Empty Activity** (la plantilla de **Jetpack Compose**;
  NO "Empty Views Activity").
- **Name:** `SintoniaGT` · **Package name:** `com.sintoniagt.app`.
- **Language:** Kotlin · **Build configuration language:** Kotlin DSL (`build.gradle.kts`).
- **Minimum SDK:** API 24 (Android 7.0) · **Target/Compile SDK:** los del entorno (37).
- **Build system:** Gradle con version catalog (`gradle/libs.versions.toml`), igual que WeatherApp2.

### Estado actual (implementado)

Proyecto en `~/AndroidStudioProjects/SintoniaGT`, creado con `Empty Activity` (Compose).

- `rootProject.name = "SintoniaGT"`, `namespace` y `applicationId` = `com.sintoniagt.app`
  (renombrado desde `com.example.sintoniagt`; paquetes y fuentes movidos a
  `java/com/sintoniagt/app/`).
- `minSdk = 24`, `targetSdk = 37`, `compileSdk` = API 37.1 (`release(37) { minorApiLevel = 1 }`),
  `versionCode = 3`, `versionName = "1.2"`.
- `buildFeatures { compose = true; buildConfig = true }`: `BuildConfig.VERSION_CODE` se usa para
  comparar con `versiones.json`.
- Versiones del catálogo: AGP 9.5.3, **Kotlin 2.5.0** (necesario porque Compose 1.13 y
  Coil 3.7 traen `kotlin-stdlib` 2.5.0; el plugin de Compose alinea KGP a 2.5.0),
  Compose BOM 2026.02.01, core-ktx 1.20.0, activity-compose 1.13.1, lifecycle 2.11.1,
  navigation-compose 2.10.2, datastore-preferences 1.3.0, Retrofit 3.0.0, Media3 1.11.2,
  Coil 3.7.0, material-icons-core 1.7.8.
- **SDK necesario:** plataforma `android-37.1` instalada en `~/Android/Sdk/platforms`
  (se descargó `platform-37.1_r01.zip` del repositorio de Google). Con solo `android-37.0`
  falla `checkDebugAarMetadata`.
- Compilación verificada: `./gradlew assembleDebug` → `BUILD SUCCESSFUL`.
- **Release firmado:** el proyecto lee `keystore.properties` (raíz, ignorado por git; ver
  `.gitignore` con `keystore.properties`, `*.jks`, `*.keystore`) y firma el release si existe.
  Sin ese archivo el release se genera sin firmar. La keystore local está en
  `~/keystores/sintoniagt-release.jks` (alias `sintoniagt`, RSA 2048, 10 000 días) y su
  respaldo de credenciales en `~/keystores/LEEME-credenciales.txt`; **nunca** compartir ni
  versionar. El `applicationId` es `com.sintoniagt.app` (`versionCode = 3`,
  `versionName = "1.2"`).
- **Release y GitHub Releases:** único build de distribución:
  `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (~2.9 MB,
  firmado v2). El repositorio guarda **solo código fuente**; cada GitHub Release adjunta el
  APK renombrado como `SintoniaGT-<versión>.apk`. **No se usa AAB ni Play Store por el
  momento**: se eliminó el AAB generado y no se ejecuta `bundleRelease`. Copias locales de APK
  fuera del repo, en `~/AndroidStudioProjects/`: `SintoniaGT-1.0.apk` (publicada),
  `SintoniaGT-1.1.apk` (publicada) y `SintoniaGT-1.2.apk` (publicada), cada
  una con su `.sha256`, junto a los archivos originales del ícono.
- **Catálogo curado local (28/12/2026):** `CatalogoCuradoLocal` lee
  `res/raw/emisoras_locales.json` con Gson (`TypeToken<List<EmisoraDto>>`) y devuelve lista
  vacía si el recurso falta o el JSON es inválido. `RadioRepository` recibe
  `catalogoCurado: CatalogoCuradoLocal? = null`, antepone `curadas` a las emisoras de la API o
  de la caché, valida URLs y de-duplica por `stationuuid` (las curadas ganan si hay choque).
  `RadioViewModel` lo inyecta en su factory con `CatalogoCuradoLocal(application, gson)`.
  Emisoras incluidas: Éxitos 90.9 FM (Central de Radio / Radio Chapín, logo
  `.../323/exitos-909-fm.a58d53e4.png`) y Galaxia La Picosa 88.5 FM (Central de Radio / Grupo
  Radial El Tajín, logo `.../289/galaxia-la-picosa-fm.a9e72810.png`).
- **HLS con content steering (28/12/2026):** los manifiestos `master.m3u8` de ambas emisoras
  traen `#EXT-X-CONTENT-STEERING` y un `PATHWAY-ID` distinto por variante; Media3 1.11.2 los
  rechaza con `ParserException: The set of available pathway IDs is inconsistent among variant
  redundant groups`. `radio/RadioMediaSourceFactory.kt` crea un `MediaSource.Factory` que usa
  `HlsMediaSource` para `.m3u8`/`application/x-mpegURL` y un parser envolvente
  (`ParserHlsSinContentSteering`) que quita la línea `#EXT-X-CONTENT-STEERING` y los atributos
  `PATHWAY-ID="..."` antes de delegar en el parser por defecto. `RadioPlaybackService` lo
  conecta con `ExoPlayer.Builder(this).setMediaSourceFactory(RadioMediaSourceFactory(this))`.
  El resto de streams (MP3/AAC) siguen usando `DefaultMediaSourceFactory`.
- **Comprobación de actualizaciones:** al abrir la app, `RadioViewModel` consulta
  `versiones.json` (raíz del repo, rama `main` de `LuisDev07/SintoniaGT`) mediante
  `VersionesRepository` (OkHttp + Gson, HTTPS, timeouts 5 s/8 s, `Cache-Control: no-cache`).
  Solo hay aviso si `versionCode` remoto > `BuildConfig.VERSION_CODE`; si es igual o menor, hay
  404, JSON inválido o no hay red, devuelve `null` sin mostrar error. El estado
  `RadioViewModel.actualizacion` se pasa a `EmisorasScreen`, que muestra arriba de la lista
  `AvisoActualizacion` («Nueva versión disponible: X.Y», botones **Descargar** y **Cerrar**).
  **Descargar** abre `URL_ULTIMA_RELEASE`
  (`https://github.com/LuisDev07/SintoniaGT/releases/latest`) en el navegador con
  `LocalUriHandler`; no descarga ni instala automáticamente y no requiere permisos nuevos.
  **Cerrar** oculta el aviso hasta la próxima apertura (`rememberSaveable` local). Usuario,
  repo, rama y URLs viven solo en `data/remote/ConfiguracionGitHub.kt`.
- **Publicar una versión nueva:** subir `versionCode`/`versionName` en `app/build.gradle.kts`,
  compilar `assembleRelease`, subir el código, publicar el GitHub Release con el APK adjunto
  (`SintoniaGT-<versión>.apk`) y **al final** actualizar `versiones.json` en `main` con los
  mismos valores y hacer push. Así el aviso nunca apunta a una release inexistente. Misma
  keystore + `applicationId` + `versionCode` mayor conserva favoritos al instalar encima.
- **Optimización R8:** en `app/build.gradle.kts`, `optimization { enable = true }` sin
  `packageScope`. **No volver a poner** `packageScope = setOf("androidx.**", "kotlin.**",
  "kotlinx.**")`: en este stack (Kotlin 2.5, OkHttp de Retrofit 3) el APK release compilaba
  pero crasheaba al abrir con `IllegalAccessError: Class kotlin.text.f extended by class ...
  is inaccessible` en `okhttp3.internal.Util.<clinit>`. Sin `packageScope` el release funciona;
  si se cambia la configuración de R8 hay que volver a probar el APK release en dispositivo.

### Mapa de archivos

```
SintoniaGT/
├── README.md                        // documentación para desarrolladores (funcionalidades, arquitectura, seguridad, guía)
├── LICENSE                          // licencia MIT (© 2026 Los autores de Sintonía GT)
├── AGENTS.md                        // esta guía de proyecto
├── versiones.json                   // última versión publicada en GitHub; la app lo consulta al abrir
├── docs/
│   ├── capturas/                    // capturas del README (01-lista … 05-modo-oscuro, 06-actualizacion;
│   │                                // PNG 720×1600)
│   └── icono/sintoniagt.svg         // fuente vectorial del ícono (radio retro, fondo transparente)
└── app/src/main/
    ├── AndroidManifest.xml
    ├── res/
    │   ├── drawable/
    │   │   ├── ic_launcher_background.xml       // fondo adaptable: bandera GT (azul-blanco-azul vertical)
    │   │   └── ic_launcher_monochrome.xml       // silueta blanca para ícono temático Android 13+
    │   ├── values/colors.xml                    // colores de plantilla y white
    │   ├── raw/emisoras_locales.json            // catálogo curado: Éxitos 90.9 FM y Galaxia La Picosa 88.5 FM
    │   ├── xml/
    │   │   ├── network_security_config.xml  // HTTPS por defecto; cleartext solo para los 9 hosts de streams http permitidos
    │   │   ├── backup_rules.xml             // Android ≤11: respaldar solo favoritos (DataStore)
    │   │   └── data_extraction_rules.xml    // Android 12+: respaldar/transferir solo favoritos
    │   └── mipmap-*/                        // adaptable anydpi-v26, foreground PNG 108–432 px y legado webp
    └── java/com/sintoniagt/app/
        ├── MainActivity.kt                  // edge-to-edge, permiso POST_NOTIFICATIONS, conecta PlaybackConnection
        ├── radio/
        │   ├── RadioPlaybackService.kt      // MediaSessionService + ExoPlayer con RadioMediaSourceFactory; callback que rechaza controladores no confiables
        │   ├── PlaybackConnection.kt        // MediaController → StateFlow<PlaybackUiState>
        │   └── RadioMediaSourceFactory.kt   // HlsMediaSource + parser que quita EXT-X-CONTENT-STEERING/PATHWAY-ID
        ├── data/
        │   ├── model/Emisora.kt             // modelo de UI (iniciales, detalle)
        │   ├── model/Actualizacion.kt       // versión nueva disponible en GitHub
        │   ├── remote/RadioDtos.kt          // EmisoraDto (Gson) + aEmisora()
        │   ├── remote/RadioApi.kt           // GET json/stations/bycountrycodeexact/GT
        │   ├── remote/RetrofitProvider.kt   // OkHttp con User-Agent SintoniaGT/1.0 (Android)
        │   ├── remote/ConfiguracionGitHub.kt // usuario, repo, rama y URLs de versiones/Release
        │   ├── remote/VersionesDtos.kt      // VersionRemotaDto (Gson) de versiones.json
        │   ├── local/FavoritosDataStore.kt  // DataStore Preferences: Set<String> de stationuuid
        │   ├── local/CatalogoCache.kt       // caché JSON en filesDir/catalogo_gt.json
        │   ├── local/CatalogoCuradoLocal.kt // lee res/raw/emisoras_locales.json (Gson)
        │   ├── repository/RadioRepository.kt // API/caché + catálogo curado + validación de URLs (stream http(s), logo solo https)
        │   └── repository/VersionesRepository.kt // consulta versiones.json y compara versionCode
        ├── viewmodel/RadioViewModel.kt      // catálogo, carga, favoritos, actualización, factory manual
        └── ui/
            ├── theme/Color.kt, Theme.kt, Type.kt
            ├── navigation/AppNavHost.kt     // rutas "lista" y "reproductor/{id}", abre GitHub Releases
            ├── screens/EmisorasScreen.kt    // TopAppBar, búsqueda, aviso de actualización, Favoritas / Todas, subir al inicio
            ├── screens/ReproductorScreen.kt // logo, nombre, corazón, estado, ▶/⏸, reintentar
            └── components/
                ├── LogoEmisora.kt           // AsyncImage (Coil) + iniciales de respaldo
                ├── BotonFavorito.kt         // corazón activo/inactivo
                ├── AvisoActualizacion.kt    // tarjeta de nueva versión con Descargar/Cerrar
                └── EmisoraCard.kt           // tarjeta con estado "En vivo"/"Cargando…"
```

### Notas de implementación

- El ícono de pausa no está en `material-icons-core`; se define como `ImageVector` propio
  (`IconoPausa`) en `ReproductorScreen.kt`. Los demás íconos son de `material-icons-core`.
- **Ícono de la app:** radio retro con fuente en `docs/icono/sintoniagt.svg`. Ícono adaptable
  (`mipmap-anydpi-v26/ic_launcher*.xml`):
  - **Fondo:** `@drawable/ic_launcher_background`
    (`res/drawable/ic_launcher_background.xml`), vector de la bandera de Guatemala en franjas
    verticales azul cielo (`#4997D0`) - blanco (`#FFFFFF`) - azul cielo. Las franjas se
    reparten en tercios sobre la zona visible de 72 dp (límites en x = 42 y x = 66 del lienzo
    de 108 dp) para que bajo la máscara se vean tres bandas iguales; el azul continúa hacia el
    sangrado exterior. Se eliminó el color `ic_launcher_background` de `values/colors.xml`.
  - **Frente:** `@mipmap/ic_launcher_foreground` (PNG por densidad de 108 a 432 px; la radio
    ocupa 47 dp del lienzo de 108 dp, centrada, para no cortarse con la máscara circular).
  - **Monocromo:** `@drawable/ic_launcher_monochrome` (vector de línea blanca para el ícono
    temático de Android 13+; con ícono temático activo el sistema ignora el fondo).
  - **Legado (API 24–25):** `ic_launcher.webp` (cuadrado redondeado) e
    `ic_launcher_round.webp` (redondo) en mdpi–xxxhdpi, con la misma bandera de fondo (tres
    franjas iguales sobre el icono completo) y la radio centrada.
  - Se eliminaron los drawables de plantilla `ic_launcher_foreground.xml` y el antiguo
    `ic_launcher_background.xml` de plantilla (hoy reemplazado por el vector de la bandera).
- El reproductor vive en `RadioPlaybackService`; la UI solo usa `PlaybackConnection`.
- `onTaskRemoved` del servicio: si sigue sonando (`playWhenReady` y hay item) no se detiene.
- **Emisoras curadas:** para agregar o corregir una emisora que no está en Radio-Browser se
  edita `res/raw/emisoras_locales.json` con los campos de `EmisoraDto` (`stationuuid` único,
  `name`, `url`, `url_resolved`, `favicon`, `tags`, `state`, `votes`, `codec`). Streams
  `http(s)`, logos solo `https`; la app aplica las mismas validaciones que a la API. Las
  curadas se muestran primero y se conservan sin red y al usar la caché.
- **HLS:** los streams `.m3u8` pasan por `RadioMediaSourceFactory`. Si otro proveedor HLS usa
  `EXT-X-CONTENT-STEERING` o un manifiesto atípico, el parser envolvente
  (`ParserHlsSinContentSteering`) es el punto a revisar; el error típico de Media3 es «The set
  of available pathway IDs is inconsistent among variant redundant groups».
- AndroidManifest: `INTERNET`, `WAKE_LOCK`, `FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`,
  `usesCleartextTraffic="false"` + `networkSecurityConfig="@xml/network_security_config"`,
  `allowBackup="true"` con reglas explícitas, servicio `.radio.RadioPlaybackService`
  `exported="true"` con `foregroundServiceType="mediaPlayback"` y filtro
  `androidx.media3.session.MediaSessionService`.

### Seguridad básica aplicada

La app no maneja cuentas, contraseñas ni datos sensibles; su riesgo está en lo que confía
(respuestas de Radio-Browser, streams/logos) y en los componentes que expone. Se aplicó
hardening proporcional, sin sistemas innecesarios (nada de cifrar favoritos, pinning ni ofuscación):

- **Red (`network_security_config.xml`):** todo el tráfico exige HTTPS por defecto
  (`cleartextTrafficPermitted="false"`). Solo se permite `http://` para los 9 hosts donde
  Radio-Browser publica streams guatemaltecos sin HTTPS: `dreamsiteradiocp.com`,
  `juventudpalabramiel.org`, `play10.tikast.com`, `radio.produccionescasaverde.com`,
  `radiolatina.live`, `stream-283.surfernetwork.com`, `stream-288.surfernetwork.com`,
  `stream.zeno.fm`, `uk3freenew.listen2myradio.com`. **Si aparece una emisora `http://` en otro
  host, hay que agregarlo al XML o no sonará** (el catálogo y los logos HTTPS no se ven
  afectados).
  - `stream-288.surfernetwork.com` se agregó porque `Radio Punto 90.5` redirige desde
    `stream.zeno.fm` a este host y sin él fallaba con "no se puede reproducir esta emisora".
- **Validación de URLs (`RadioRepository.urlPermitida`):** se parsea con `toUri()` y se exige
  esquema permitido y host no vacío. Streams: solo `http`/`https` (si no, se descarta la
  emisora). Logos: solo `https` (si viene en `http` u otro esquema se ignora y la interfaz
  muestra las iniciales; ya no hace peticiones en claro para logos). La validación se aplica
  a la respuesta de la API, al catálogo en caché y al catálogo curado local.
- **Controladores del MediaSession (`RadioPlaybackService`):** el servicio sigue
  `exported="true"` para los controles del sistema (notificación, Bluetooth, Android Auto,
  Asistente), pero el `MediaSession.Callback` sobrescribe `onConnectAsync` y **rechaza** a
  cualquier controlador con `ControllerInfo.isTrusted == false` (una app cualquiera ya no
  puede leer ni controlar la sesión). Los controladores confiables (misma app, sistema,
  apps con `MEDIA_CONTENT_CONTROL`, listeners de notificaciones) reciben los comandos por
  defecto. Requiere `@OptIn(UnstableApi::class)` y `listenablefuture` de Guava (transitivo
  de Media3).
- **Copias de seguridad:** `allowBackup` sigue activo, pero `backup_rules.xml` (≤ API 30) y
  `data_extraction_rules.xml` (≥ API 31) incluyen solo
  `file:datastore/favoritos_sintonia_gt.preferences_pb`; la caché `catalogo_gt.json` queda
  fuera. Si en el futuro se guarda algo sensible, hay que actualizar estas reglas.
- **Permisos:** solo los justificados por la función (red, audio en primer plano,
  notificaciones, wake lock); sin almacenamiento, ubicación, cámara ni contactos. La
  comprobación de actualizaciones no agregó permisos.
- **Comprobación de actualizaciones:** solo hace `GET` HTTPS a `raw.githubusercontent.com`
  para leer `versiones.json`; no envía datos del usuario. El JSON solo aporta `versionCode`
  (entero) y `versionName` (texto) y se ignora si es inválido o incompleto. La URL de descarga
  no viene del JSON: es la constante HTTPS `URL_ULTIMA_RELEASE` de `ConfiguracionGitHub.kt`;
  el botón solo abre el navegador y el usuario decide si descarga e instala. No hay descarga
  ni instalación automática ni permiso de instalación de paquetes.
- **Fuera de alcance a propósito:** certificate pinning, cifrado de DataStore, ofuscación
  como seguridad, `FLAG_SECURE`, detección de root.
- **Distribución:** el APK de depuración no debe compartirse (cualquiera podría reempaquetarlo
  con malware); para distribuir está el **APK release firmado**, adjunto en cada GitHub Release.
  No se usa AAB ni Play Store por el momento. La keystore y sus contraseñas son locales y no
  se versionan; si se pierde, no se pueden publicar actualizaciones que conserven los
  favoritos de los usuarios (Android rechaza instalar encima con otra firma).

### Documentación y licencia

- **`README.md`** es la documentación de entrada para desarrolladores: cómo descargar la app
  (GitHub Releases), funcionalidades, capturas, actualizaciones (`versiones.json`), arquitectura,
  requisitos, cómo compilar y publicar releases, origen de las emisoras (peticiones a
  Radio-Browser), seguridad, estructura, guía para modificarla, pruebas y limitaciones.
- **Regla:** todo lo que se agregue o cambie en la app (funcionalidad, archivo, permiso, política
  de seguridad, dependencia relevante) se documenta en `AGENTS.md` y, si afecta a desarrolladores,
  también en `README.md`.
- **Licencia:** MIT en `LICENSE` (© 2026 Los autores de Sintonía GT). Cubre el código; los logos
  e imágenes de las emisoras pertenecen a cada radio y los datos del catálogo son de Radio-Browser.
- El repo Git local está en la rama `main` con remoto
  `https://github.com/LuisDev07/SintoniaGT` (source only). No se versionan `local.properties`,
  `.idea/`, `build/`, `app/build/`, `keystore.properties`, `*.jks`, `*.apk` ni `*.aab` (ver
  `.gitignore`). Los APK van adjuntos a GitHub Releases; el usuario los sube manualmente.

### Pruebas realizadas (emulador `emulator-5554`)

- Lista cargada desde Radio-Browser (~91 emisoras de GT) con logos reales y respaldo de iniciales.
- Búsqueda: escribir `kiss` filtra a "Kiss FM 97.7".
- Tocar una emisora abre `ReproductorScreen`, reproduce automáticamente (MediaSession `state=PLAYING`),
  muestra "EN VIVO" y el botón de pausa.
- Corazón en reproductor y en tarjeta; la emisora pasa a la sección "Favoritas" arriba,
  se resalta la tarjeta sonando y persiste tras `am force-stop` + reabrir la app.
- Botón atrás: vuelve a la lista y el audio sigue sonando.
- `KEYCODE_MEDIA_PAUSE` / `KEYCODE_MEDIA_PLAY` pausan y reanudan (controles de MediaSession).
- HOME + `KEYCODE_SLEEP`: sigue `PLAYING`, servicio en primer plano
  (`isForeground=true`, `types=0x2` mediaPlayback, notificación MediaStyle con título y texto).
- Modo oscuro verificado con `cmd uimode night yes` (paleta oscura aplicada correctamente).
- Botón "Subir al inicio" en la lista (`SmallFloatingActionButton` con `KeyboardArrowUp`,
  `primary`/`onPrimary`): aparece tras bajar ~4 tarjetas (`firstVisibleItemIndex > 2` u
  offset > 400 px, con fade+scale), oculto al inicio y en listas vacías/cortas; al tocarlo
  hace `animateScrollToItem(0)` y se oculta. Verificado en claro y oscuro.
- Seguridad (27/12/2026): con una prueba de instrumentación temporal
  (`NetworkSecurityPolicy.isCleartextTrafficPermitted`) se confirmó `true` para
  `stream.zeno.fm`, `play10.tikast.com` y `radio.produccionescasaverde.com`, y `false` para
  `example.com`, `www.radiocultural.org` y `de1.api.radio-browser.info` (1 test, 0 fallos;
  la prueba temporal se borró después). En el emulador: la emisora `http://` "Radio 107
  Exito - 107.1 FM" (`play10.tikast.com`) reproduce (`PLAYING`), igual que la favorita HTTPS
  "Emisoras Unidas 89.7"; `KEYCODE_MEDIA_PAUSE`/`PLAY` y la reproducción en segundo plano
  siguen funcionando con el callback de controladores. `./gradlew :app:lintDebug` termina
  sin errores (solo quedan avisos informativos de versiones nuevas, colores de plantilla sin
  usar y textos hardcodeados).
- Ícono de la app (27/12/2026): reemplazado el ícono de plantilla por el de radio retro.
  Verificado en el emulador en el launcher (máscara circular) y en la ficha de la app; el
  vector monocromo se renderizó con una prueba de instrumentación temporal (1 test, 0 fallos;
  la prueba se borró después).
- Fondo de la bandera en el ícono (29/12/2026): el fondo adaptable pasó de color sólido
  `#1565C0` a la bandera de Guatemala (azul-blanco-azul vertical) y se regeneraron los íconos
  legados `.webp` de mdpi a xxxhdpi con la radio sobre la bandera. `./gradlew assembleDebug
  :app:lintDebug assembleRelease` → `BUILD SUCCESSFUL`, lint sin errores. Release firmado
  instalado con `adb install -r` sobre el emulador (conserva datos, misma firma): la ficha de
  la app muestra el ícono circular con las tres franjas y la radio centrada.
- Release (27/12/2026, build inicial): `./gradlew assembleRelease` → `BUILD SUCCESSFUL`.
  `apksigner verify` confirmó firma v2 del APK. Se generó un AAB en ese momento; **se eliminó**
  y ya no forma parte del flujo (distribución solo por GitHub Releases). La primera compilación
  con `packageScope` incluido crasheaba al abrir por R8/OkHttp (`IllegalAccessError` en
  `okhttp3.internal.Util`); se quitó `packageScope` y se reinstaló: con R8 activo cargan lista
  y logos, la búsqueda `kiss` filtra a Kiss FM 97.7, reproducen «Emisoras Unidas 89.7» (HTTPS)
  y «Radio 107 Exito - 107.1 FM» (HTTP), el corazón persiste tras `am force-stop`,
  `KEYCODE_MEDIA_PAUSE`/`PLAY` y segundo plano (`isForeground=true`) funcionan, y logcat no
  muestra excepciones.
- Actualizaciones (27/12/2026): `./gradlew testDebugUnitTest` → 8 tests, 0 fallos
  (`ExampleUnitTest` de plantilla + 7 de `VersionesRepositoryTest`: versión mayor, igual y
  menor; JSON inválido/incompleto; lectura HTTP con `User-Agent` y `Cache-Control: no-cache`;
  HTTP 404; sin conexión). En el emulador, con una URL HTTPS temporal que devolvía
  `{"versionCode":2,"versionName":"1.1"}`, el build debug mostró «Nueva versión disponible:
  1.1» al abrir, **Descargar** abrió Chrome en
  `https://github.com/LuisDev07/SintoniaGT/releases/latest`, **Cerrar** ocultó el aviso y con
  modo avión no apareció ni hubo errores; el mismo aviso se verificó en release con R8 activo.
  La URL temporal se restauró a `raw.githubusercontent.com/LuisDev07/SintoniaGT/main/versiones.json`
  (verificado en el APK release final) y `versiones.json` queda en 1.0. Captura:
  `docs/capturas/06-actualizacion.png`. Con la URL real y el repo aún sin publicar (404), el
  release final abre normal, carga la lista y no muestra aviso ni excepciones.
- Release final con actualizaciones (27/12/2026): `./gradlew testDebugUnitTest assembleDebug
  assembleRelease` → `BUILD SUCCESSFUL`; APK 2.9 MB, firma v2 verificada, `versionCode=1`,
  `versionName=1.0`, SHA-256 `a8694ad65f3f8c6386aa031274d3361a327ce0f353695e6f627cc9e60b74d930`.
  Instalado en el emulador: reproduce «Emisoras Unidas 89.7» (HTTPS), `KEYCODE_MEDIA_PAUSE`/
  `PLAY` responden y el servicio sigue en primer plano al ir a HOME. Copia local:
  `~/AndroidStudioProjects/SintoniaGT-1.0.apk` con `SintoniaGT-1.0.apk.sha256` (fuera del repo).
- **Emisoras curadas, HLS y Radio Punto 90.5 (28/12/2026):**
  - `./gradlew testDebugUnitTest :app:lintDebug` → 13 tests, 0 fallos (`ExampleUnitTest` 1,
    `VersionesRepositoryTest` 7, `CatalogoCuradoLocalTest` 3,
    `RadioMediaSourceFactoryTest` 2) y lint sin errores.
  - En el emulador (builds debug y release firmado con R8), la lista muestra arriba «Éxitos
    90.9 FM» y «Galaxia La Picosa 88.5 FM» con logos reales; ambas reproducen automáticamente
    (`state=PLAYING` en MediaSession, `error=null`) y siguen ahí al reiniciar la app. Sin
    excepciones en logcat. Antes del parser de `RadioMediaSourceFactory`, Media3 fallaba con
    `ParserException: The set of available pathway IDs is inconsistent among variant redundant
    groups` por el `EXT-X-CONTENT-STEERING` de los manifiestos de CloudFront.
  - «Radio Punto 90.5 Guatemala» se busca con `Punto` y reproduce (`PLAYING`) en debug y en
    release con R8, confirmando que la redirección a `stream-288.surfernetwork.com` sigue
    funcionando.
  - `./gradlew assembleRelease` → `BUILD SUCCESSFUL`; `apksigner verify` confirma firma v2.
    SHA-256 del build previo: `2d95a7a0a8165079d20bbde32cfd5ca96e56e65c9876b0bc4a913e5b6633bf40`
    (`versionCode=1`, `versionName=1.0`).
- **Release 1.1 (28/12/2026):** `versionCode = 2`, `versionName = "1.1"` en
  `app/build.gradle.kts`; `./gradlew testDebugUnitTest :app:lintDebug assembleRelease` →
  `BUILD SUCCESSFUL` (13 tests, 0 fallos, lint sin errores). `apksigner verify` confirma firma
  v2; `aapt2 dump badging` confirma `versionCode='2' versionName='1.1'`; SHA-256
  `e84a13fc086a768507ba6cdd4c2e7b0b32d782fc465c6c469dc5f35e72513d95`. Copia local:
  `~/AndroidStudioProjects/SintoniaGT-1.1.apk` y `.sha256`. Instalado con `adb install -r`
  sobre la 1.0 en el emulador (conserva datos): sin aviso de actualización con
  `versiones.json` todavía en 1.0; Éxitos 90.9 FM, Galaxia La Picosa 88.5 FM y Radio Punto
  90.5 reproducen (`PLAYING`) sin errores en logcat. Después de publicar la release v1.1 en
  GitHub, `versiones.json` se actualizó a `{"versionCode": 2, "versionName": "1.1"}` y se
  hizo push a `main`; con la app 1.0 instalada en el emulador se verificó que aparece «Nueva
  versión disponible: 1.1» al abrir, y que al reinstalar la 1.1 el aviso desaparece.
- **Release 1.2 (29/12/2026):** `versionCode = 3`, `versionName = "1.2"` en
  `app/build.gradle.kts` y `versiones.json`; `./gradlew testDebugUnitTest :app:lintDebug
  assembleRelease` → `BUILD SUCCESSFUL` (13 tests, 0 fallos, lint sin errores). `apksigner
  verify` confirma firma v2; `aapt2 dump badging` confirma `versionCode='3' versionName='1.2'`;
  SHA-256 `09400ab3e94dd4b0f1a3e54d88f96648fdea6f8417827cdcb851601cba5263d4`. Copia local:
  `~/AndroidStudioProjects/SintoniaGT-1.2.apk` y `.sha256`. Incluye el nuevo ícono con la
  bandera de Guatemala. Release v1.2 publicada en GitHub con el APK adjunto y `versiones.json`
  en `main` actualizado a `versionCode = 3`, `versionName = "1.2"`.
- `./gradlew assembleDebug` → `BUILD SUCCESSFUL`, APK en
  `app/build/outputs/apk/debug/app-debug.apk`.

## 3. Stack técnico

- Kotlin, Jetpack Compose + Material 3.
- Retrofit + Gson (API), DataStore Preferences (favoritos), caché JSON del catálogo.
- Media3 ExoPlayer 1.11.2 + MediaSession (`media3-exoplayer`, `media3-session`, `media3-exoplayer-hls`).
- Navigation Compose 2.10.2, Lifecycle ViewModel/Runtime Compose, Coil 3.7 (logos).
- AGP 9.5.3, Kotlin 2.5.0, compileSdk 37.1.

## 4. Paleta de colores (Material 3)

Identidad: azul cielo guatemalteco (primario), verde azulado (secundario), ámbar para
"en vivo"/destacados y rojo-rosa solo para el corazón de favorito. El corazón **no** usa el
color de error del tema.

### Tema claro

| Rol M3 | Hex | Uso |
|---|---|---|
| `primary` | `#1565C0` | botón ▶/⏸, TopAppBar, íconos activos |
| `onPrimary` | `#FFFFFF` | texto/ícono sobre primario |
| `primaryContainer` | `#D6E4FF` | fondos suaves, tarjeta sonando |
| `onPrimaryContainer` | `#001C3B` | texto sobre primaryContainer |
| `secondary` | `#00897B` | acentos secundarios |
| `onSecondary` | `#FFFFFF` | — |
| `secondaryContainer` | `#B2DFDB` | chips/tags |
| `onSecondaryContainer` | `#00201C` | — |
| `tertiary` | `#F59E0B` | indicador "en vivo", estrellas/destacados |
| `onTertiary` | `#3A2500` | — |
| `tertiaryContainer` | `#FFE0A3` | badges |
| `onTertiaryContainer` | `#261600` | — |
| `background` | `#F8FAFC` | fondo de pantallas |
| `onBackground` | `#111827` | texto principal |
| `surface` | `#FFFFFF` | tarjetas |
| `onSurface` | `#111827` | texto en tarjetas |
| `surfaceVariant` | `#E3E8EF` | buscador, separadores |
| `onSurfaceVariant` | `#4B5563` | texto secundario (tags, ciudad) |
| `outline` | `#94A3B8` | bordes |
| `error` | `#DC2626` | errores de stream |

### Tema oscuro

| Rol M3 | Hex |
|---|---|
| `primary` | `#90C2FF` |
| `onPrimary` | `#00325B` |
| `primaryContainer` | `#0B4A8A` |
| `onPrimaryContainer` | `#D6E4FF` |
| `secondary` | `#4DD0C1` |
| `onSecondary` | `#003731` |
| `secondaryContainer` | `#005048` |
| `onSecondaryContainer` | `#B2DFDB` |
| `tertiary` | `#FFC857` |
| `onTertiary` | `#422C00` |
| `tertiaryContainer` | `#5F4100` |
| `onTertiaryContainer` | `#FFE0A3` |
| `background` | `#0E1621` |
| `onBackground` | `#E6EDF5` |
| `surface` | `#141E2B` |
| `onSurface` | `#E6EDF5` |
| `surfaceVariant` | `#253244` |
| `onSurfaceVariant` | `#B6C2D2` |
| `outline` | `#8291A5` |
| `error` | `#FF6B6B` |

### Colores personalizados (fuera del `ColorScheme`)

| Nombre | Claro | Oscuro | Uso |
|---|---|---|---|
| `Favorito` | `#E11D48` | `#FB7185` | corazón activo |
| `FavoritoInactivo` | `#94A3B8` | `#8291A5` | corazón apagado |
| `EnVivo` | `#22C55E` | `#4ADE80` | puntito "en vivo" / sonando |

### Reglas de uso

- `dynamicColor = false`: se usa la paleta fija de la app (no Material You) para mantener la identidad.
- Se respeta `isSystemInDarkTheme()`: modo claro/oscuro automático.
- Tarjetas: `RoundedCornerShape(16.dp)` sobre `surface`; tarjeta de la emisora sonando con
  borde/fondo `primaryContainer`.
- `Scaffold`/pantallas sobre `background`; `TopAppBar` con `primary` o `surface` según diseño.
- Todos los colores viven en `ui/theme/Color.kt` y los esquemas en `ui/theme/Theme.kt`.

## 5. Flujo de usuario

```
Abrir app → lista de emisoras (con buscador) → tocar una → suena y se abre el reproductor
                                                             ├─ ▶ / ⏸
                                                             ├─ ♥ (favorita)
                                                             └─ atrás / salir / apagar pantalla → sigue sonando
```

- **Con barra de búsqueda** en la lista: filtra localmente por nombre, frecuencia o tags.
- Sin filtros avanzados, sin ordenar, sin selector de países, sin ajustes, sin menús extra.
- La lista muestra las **favoritas primero** (con su corazón) y luego el resto; las favoritas
  se marcan con el corazón y se guardan solo en el dispositivo, sin cuenta.

## 6. MVP (v1)

- [x] Proyecto nuevo `SintoniaGT` (Empty Activity, Compose).
- [x] Catálogo de emisoras de Guatemala desde Radio-Browser + caché local (si no hay red, última lista).
- [x] Pantalla **Lista** (`EmisorasScreen`): `TopAppBar` "Sintonía GT", **campo de búsqueda**, y `LazyColumn` de tarjetas
      (logo, nombre, tags/frecuencia, corazón, indicador si está sonando). Favoritas arriba.
- [x] Corazón en tarjeta y en reproductor; favoritos en DataStore local (`Set<String>` de `stationuuid`), sin cuenta.
- [x] Pantalla **Reproductor** (`ReproductorScreen`): logo, nombre, tags, corazón, botón grande ▶/⏸, indicador de buffering y error + "Reintentar".
      Se abre al tocar una emisora y **reproduce automáticamente**. Nada más.
- [x] **Segundo plano**: `MediaSessionService` en primer plano con notificación y controles (play/pausa), reproducción con pantalla apagada y al salir de la app.
- [x] Permisos: `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS` (runtime en Android 13+), `WAKE_LOCK`, `usesCleartextTraffic` para streams HTTP.
- [x] Audio focus, pausa al desconectar audífonos, `setWakeMode(WakeMode.NETWORK)`.
- [x] Navegación `lista` ↔ `reproductor/{stationUuid}` (se pasa solo el ID).

### Descartado explícitamente para el MVP

- Filtros por género/ciudad/frecuencia.
- Mini reproductor en la lista.
- Ajustes, perfiles, cuentas, onboarding largo, selector de tema.

## 7. Ideas futuras (NO hacer salvo que se pida)

- Temporizador de apagado (sleep timer).
- Ecualizador / refuerzo de volumen.
- Widget de inicio, Android Auto, Chromecast, Asistente.
- Compartir emisora, deep links, importar/exportar favoritos.
- Historial de escuchadas recientemente, sección de novedades/populares.
- Catálogo curado local ampliado (ya existe `res/raw/emisoras_locales.json` con Éxitos 90.9 y
  Galaxia 88.5; agregar más solo si falta alguna emisora importante).
- Contribuir a Radio-Browser (click/voto).
- Migrar a Room, WorkManager, pull-to-refresh.
- Splash screen, animaciones Lottie, vista de cuadrícula.
- Tests unitarios/UI, CI, Crashlytics/analítica.
- AAB y publicación en Play Store (fuera del alcance por ahora; la distribución es por GitHub Releases).

## 8. Criterios de calidad (Definition of Done)

- Compila con `./gradlew assembleDebug` sin errores.
- La reproducción sigue con pantalla apagada, con la app en segundo plano y al volver a abrir.
- Los favoritos persisten tras cerrar y reabrir la app, sin pedir cuenta, y aparecen primero en la lista.
- Cualquier stream caído muestra error claro y no rompe la app.
- Sin permisos innecesarios; favoritos y caché se quedan en el dispositivo.

## 9. Convenciones sugeridas

- Paquete base: `com.sintoniagt.app`; capas `ui/`, `viewmodel/`, `data/`, `radio/` (playback).
- Textos de UI en español de Guatemala.
- Un `ViewModel` compartido por Activity para lista/reproductor.
- El reproductor siempre se maneja vía `PlaybackConnection` (MediaController), nunca con un ExoPlayer suelto en la UI.
- Favoritos siempre vía `FavoritosDataStore`; nada de cuentas ni servidores propios.

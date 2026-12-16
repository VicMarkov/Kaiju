# Kaiju Inventario

Aplicación Android de control de inventario desarrollada para **DSY1105 – Desarrollo de Aplicaciones Móviles (Duoc UC, 2026-2)**.

## Equipo

- José Miguel Ibarra
- Vicente Markov

## Enlaces
- [Carpeta Drive Documentación](https://drive.google.com/drive/folders/1XVNdkNJVGLbfVO5wp6tTfsx-2Sh3pwK7?usp=drive_link)
- [Kaiju Backend](https://github.com/josemiguelgit/Kaiju-Backend)
- [Video Presentación José Miguel Ibarra](https://drive.google.com/file/d/1e3zuZWZ7UYT9od3ymWfmq02AQBtaA52i/view?usp=drive_link)

## Stack tecnológico

- **Android:** Kotlin, Jetpack Compose, Material 3, Navigation Compose y arquitectura MVVM.
- **Estado y asincronía:** StateFlow y Kotlin Coroutines.
- **Inventario local:** Room / SQLite con DAOs y transacciones.
- **Cuentas remotas:** backend Node.js, Express y PostgreSQL; autenticación JWT y comunicación mediante Retrofit.
- **API externa:** The Cat API con Retrofit/Gson y Coil para imágenes.
- **Testing:** Kotest, MockK, JUnit, coroutines-test, pruebas instrumentadas AndroidX y JaCoCo.

## Funcionalidades

| Módulo | Función |
| --- | --- |
| Autenticación | Inicio de sesión por correo y contraseña con usuarios del backend. |
| Catálogo | Listado, búsqueda por nombre/código y filtro por categoría; indicador de stock. |
| Productos | Crear, editar y consultar detalles y fotografías de evidencia. |
| Movimientos | Entradas, salidas por venta/consumo y ajustes con reglas y permisos. |
| Historial | Movimientos por producto. |
| Alertas | Detección de stock bajo y notificaciones locales con permiso Android. |
| Usuarios | Administración remota: listar, crear, editar, desactivar y reactivar. |
| Easter Egg | Pantalla oculta de fotografías e información de gatos mediante The Cat API. |

### Persistencia y backend

- Los **productos, movimientos e historial** se guardan localmente en SQLite mediante Room, y persisten al cerrar y abrir la aplicación.
- Las **cuentas de usuario** usadas para autenticación y administración se gestionan en PostgreSQL a través del backend REST.
- El inventario local **no se sincroniza automáticamente** con PostgreSQL.
- Los datos precargados en `repository/DatosDePrueba.kt` son ficticios.

### Roles y seguridad

La aplicación contempla **Administrador**, **Vendedor** y **Encargado de inventario**. Cada rol tiene operaciones disponibles según las reglas de autorización; el backend protege los endpoints de gestión de usuarios.

- Usuario activo y contraseña correcta: inicio de sesión normal.
- Correo inexistente o contraseña incorrecta: error de credenciales.
- Usuario desactivado con contraseña correcta: **«Usuario inhabilitado. Contacta al administrador para solicitar la reactivación de tu cuenta.»**. No se emite un JWT.

Repositorio backend: [Kaiju-Backend](https://github.com/josemiguelgit/Kaiju-Backend).

## Arquitectura

Paquetes bajo `app/src/main/java/com/example/kaiju/`:

```text
MainActivity.kt        Punto de entrada
navigation/           Rutas y NavHost, menú por rol y activación del Easter Egg
model/                Modelos, DTO, formularios, reglas y validadores
database/             KaijuDatabase, DAOs y convertidores Room
repository/           Acceso a Room, Retrofit, API externa y datos de prueba
viewmodel/            Estado observable y coordinación de operaciones
ui/screen/            Pantallas Compose
ui/components/        Componentes reutilizables de presentación
ui/theme/             Colores, tipografía y formas
```

```text
Pantallas Compose
       ↕
ViewModels (StateFlow, Coroutines)
       ↕
Repositorios
       ├── Room/SQLite (inventario y movimientos)
       ├── Retrofit → Express/PostgreSQL (cuentas y JWT)
       └── Retrofit → The Cat API (imágenes y datos de gatos)
```

Algunas pantallas contienen decisiones funcionales de presentación y acceso visible; estas se comprueban con pruebas instrumentadas además de las pruebas de la lógica en modelos y ViewModels.

## Recursos nativos

- **Cámara:** captura de fotografías de evidencia desde el detalle del producto, con guardado privado en el dispositivo.
- **Notificaciones:** aviso de productos con stock bajo; en Android 13+ solicita `POST_NOTIFICATIONS` cuando corresponde.
- **Diseño:** interfaz Material 3 con colores verde y ámbar definidos en `ui/theme/`.

## Configuración local

Requisitos: Android Studio, Android SDK compatible, JDK y Gradle Wrapper incluido. Min SDK: **24**.

Completar `local.properties` (archivo privado, no subir al repositorio):

```properties
KAIJU_BACKEND_URL=http://TU_IP_O_HOST:3000/
CAT_API_KEY=TU_CLAVE_PERSONAL_THE_CAT_API
KAIJU_STORE_PASSWORD=TU_CONTRASENA_DE_ALMACEN
KAIJU_KEY_ALIAS=TU_ALIAS_DE_FIRMA
KAIJU_KEY_PASSWORD=TU_CONTRASENA_DE_CLAVE
```

La URL base para Retrofit debe terminar en `/`. La configuración HTTP se utiliza para demostraciones académicas; para transmitir credenciales reales se requiere **HTTPS**. Las propiedades del backend y de The Cat API se incorporan a BuildConfig en la compilación: excluirlas de Git no impide que una clave embebida pueda extraerse de un APK.

### Compilar e instalar debug

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

## Easter Egg: The Cat API

1. Iniciar sesión y abrir **Catálogo**.
2. Presionar **10 veces «Catálogo»** en el menú inferior.
3. Se abre la **pantalla propia «Sorpresa felina»** (`api-externa`), que no aparece como opción permanente del menú.
4. La pantalla muestra una fotografía e información de la raza cuando está disponible; **«Otro gato»** solicita otra consulta.
5. **«Reintentar»** permite repetir una consulta fallida y **«Volver al catálogo»** regresa a inventario.

Endpoint principal: `GET https://api.thecatapi.com/v1/images/search` con parámetros para recuperar fotografías y datos de razas.

Archivos clave: `CatApiService.kt`, `CatRepository.kt`, `ApiExternaViewModel.kt`, `PantallaApiExterna.kt` y `navigation/AppNavHost.kt`. Usa Retrofit, Gson, StateFlow, corrutinas y Coil. El ViewModel gestiona carga, resultado y error y evita consultas simultáneas.

**Importante:** la versión actual usa **una pantalla Compose**, no el antiguo `DialogoEasterEgg.kt`.

## Pruebas y cobertura

### Pruebas unitarias

Kotest, JUnit, MockK y coroutines-test para las reglas de inventario, stock, validaciones, filtros, ViewModels y respuestas HTTP.

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Informe: `app/build/reports/tests/testDebugUnitTest/index.html`.

### Pruebas instrumentadas

Pruebas AndroidX en emulador para persistencia Room, transacciones, pantallas, permisos y acciones de usuario.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Informe JaCoCo combinado

```powershell
.\gradlew.bat :app:createDebugUnitTestCoverageReport
.\gradlew.bat :app:createDebugAndroidTestCoverageReport
.\gradlew.bat :app:jacocoCoberturaLogica
```

Informe: `app/build/reports/jacoco/coberturaLogica/html/index.html`.

**Último resultado documentado:** **83% de instrucciones** y **72% de ramas**, con **5.780 de 6.948 instrucciones cubiertas**, medido sobre `model`, `viewmodel`, `repository` y `database`.

**Alcance y limitaciones:** este 83% **no es la cobertura global de la aplicación**. La tarea JaCoCo excluye `ui/screen`, `ui/components`, `navigation` y `ui/theme`; las pruebas instrumentadas de UI tienen un informe separado. También se excluye cierto código generado por Room/Gradle. El resultado corresponde a las ejecuciones locales documentadas y puede cambiar al regenerarlo.

Los informes dentro de `app/build` son archivos generados y no suelen subirse a Git; las capturas y reportes pertinentes deben acompañar el informe de testing EFT.

## APK release firmado

El proyecto define `signingConfigs` en `app/build.gradle.kts` y lee las credenciales de firma desde `local.properties`. El archivo JKS esperado es privado:

```text
entrega/kaiju-firma.jks
```

**No publicar** el JKS, contraseñas, tokens ni claves privadas. Mantener una copia segura de la clave para futuras versiones.

Compilar:

```powershell
.\gradlew.bat :app:assembleRelease
```

Archivo esperado: `app/build/outputs/apk/release/app-release.apk`.

Verificar usando `apksigner.bat` del Android SDK:

```powershell
& $apksigner verify --verbose --print-certs "app\build\outputs\apk\release\app-release.apk"
```

La variable `$apksigner` debe contener la ruta real del ejecutable. El verificador debe indicar `Verifies` y al menos un esquema de firma válido.

Puede guardarse una copia en `entrega/Kaiju-release.apk` y comparar los hashes SHA-256 de ambos **archivos APK** para demostrar que la copia es idéntica. Este hash de archivo es distinto de la huella SHA-256 del certificado firmante.

Si existe una versión debug instalada con un certificado distinto, Android puede rechazar la actualización (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Desinstalar la versión anterior permite instalar el release, pero **elimina los datos locales de la app en ese dispositivo**.

## Checklist de entrega EFT

- Código fuente completo y commits de ambos integrantes.
- Backend accesible y versión final funcional.
- APK release firmado e instalado; evidencia de firma y hashes.
- Pruebas unitarias e instrumentadas aprobadas, reporte de cobertura y explicación del alcance.
- Evidencias de login, permisos por rol, CRUD de usuarios, movimientos, persistencia, cámara, alertas y Easter Egg.
- PDF técnico, informe de testing, video de presentación y enlaces accesibles.
- Sin secretos ni claves privadas expuestas.

## Repositorios

- [Kaiju Android](https://github.com/VicMarkov/Kaiju)
- [Kaiju-Backend](https://github.com/josemiguelgit/Kaiju-Backend)

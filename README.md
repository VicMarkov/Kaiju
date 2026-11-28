# Kaiju Inventario

AplicaciÃ³n Android de **control de inventario** para el caso **Kaiju**: catÃ¡logo de productos, registro de movimientos (entrada, salida y ajuste), trazabilidad y alertas de stock bajo.

- Asignatura: **DSY1105 Â· Desarrollo de Aplicaciones MÃ³viles** Â· Duoc UC Â· 2026-2
- Base: GuÃ­a 10 Â· *Proyecto Kaiju: base del proyecto y avance*
- Stack: Kotlin Â· Jetpack Compose Â· Material3 Â· MVVM

## Equipo

|---|

Vicente Markov


JosÃ© Miguel Ibarra

|---|

vi.markov@duocuc.cl

jo.ibarrav@duocuc.cl

## DescripciÃ³n de la app

La app permite iniciar sesiÃ³n con un usuario de prueba (administrador, vendedor o encargado de inventario) y muestra solo las opciones que le corresponden a ese perfil.

- **CatÃ¡logo**: lista de productos con buscador por nombre o cÃ³digo, filtro por categorÃ­a y marca de stock bajo.
- **Detalle de producto**: datos del producto e historial de movimientos, del mÃ¡s reciente al mÃ¡s antiguo.
- **Formulario de producto** (solo administrador): crear o editar productos con validaciÃ³n campo a campo.
- **Movimiento**: registro de entradas, salidas (venta o consumo) y ajustes de inventario con validación por rol.
- **Alertas**: productos con stock igual o menor al stock mÃ­nimo; al tocar uno se abre su detalle.

## Estructura

OrganizaciÃ³n por capas (GuÃ­a 10, secciÃ³n 3), bajo `app/src/main/java/com/example/kaiju/`:

```
MainActivity.kt          // solo llama a AppNavHost()
navigation/              // rutas (sealed) y NavHost con menÃº inferior
model/                   // Producto, Movimiento, Usuario (entidades Room), estados de formularios
database/                // KaijuDatabase (SQLite/Room) y DAOs de productos, movimientos y usuarios
repository/              // InventarioRepository (Ãºnica puerta a los datos) y DatosDePrueba
viewmodel/               // SesionViewModel e InventarioViewModel (reglas RN)
ui/screen/               // las 6 pantallas
ui/components/           // TarjetaProducto e IndicadorStock
ui/theme/                // colores y tipografÃ­a
```

Las pantallas solo muestran estado; la validaciÃ³n y las reglas de negocio viven en el `InventarioViewModel`; el `InventarioRepository` es el Ãºnico que guarda los datos, en una **base SQLite local gestionada con Room** (`database/`, tablas `productos`, `movimientos` y `usuarios`). Si algÃºn dÃ­a se conecta a una BD remota, se reemplaza solo esa capa, sin tocar pantallas ni ViewModels.

## Decisiones del equipo (secciÃ³n 6 de la GuÃ­a 10)

Cada decisiÃ³n debe justificarse con la necesidad del caso.

| DecisiÃ³n | DecisiÃ³n tomada | JustificaciÃ³n |
|---|---|---|
| Dos recursos nativos | *Pendiente* | *Pendiente* |
| Animaciones | *Pendiente* | *Pendiente* |
| Un mÃ³dulo propio | *Pendiente* | *Pendiente* |
| Identidad visual | Paleta **verde bosque + Ã¡mbar** en `ui/theme/` (`Color.kt`, esquemas claro y oscuro completos, color dinÃ¡mico desactivado), tipografÃ­a con tÃ­tulos en negrita (`Type.kt`), formas redondeadas (`Shapes.kt`) y la mascota de `iconokaiju.png` como Ã­cono de launcher e imagen de marca en el login | Verde = inventario saludable; Ã¡mbar = acento de alertas/reposiciÃ³n; rojo solo para stock crÃ­tico. Paleta fija (no Material You) para que la app tenga la misma identidad en cualquier dispositivo. El Ã­cono se genera adaptativo (API 26+) con fondo verde `#C8E6C9` y PNG legacy para API 24-25, todo desde `iconokaiju.png` |

## CÃ³mo compilar y probar

```powershell
cd Kaiju
.\gradlew.bat assembleDebug     # genera el APK de debug
.\gradlew.bat installDebug      # instala en el emulador/dispositivo conectado
```

## Easter Egg â€“ IntegraciÃ³n con The Cat API.

### DescripciÃ³n

KaijuApp incorpora una funcionalidad oculta para demostrar el consumo de una API REST externa mediante Retrofit, Kotlin y Jetpack Compose.

Al presionar **10 veces el botÃ³n CatÃ¡logo** del menÃº inferior, aparece una ventana que muestra:

- Una imagen aleatoria de un gato.
- InformaciÃ³n de su raza, origen, temperamento y esperanza de vida.
- Un consejo local de salud felina.
- La opciÃ³n **Otro gato**, que permite solicitar una nueva fotografÃ­a.
- La opciÃ³n **Cerrar**, que permite regresar al catÃ¡logo.

### API utilizada

**Nombre:** The Cat API

**Sitio web:** https://thecatapi.com/

**Endpoint principal:**

`GET https://api.thecatapi.com/v1/images/search?limit=1&has_breeds=1&include_breeds=1`

La solicitud utiliza la cabecera `x-api-key` y obtiene una respuesta JSON con fotografÃ­as y metadatos de razas.

### TecnologÃ­as y arquitectura

La implementaciÃ³n sigue el patrÃ³n MVVM:

| Capa | Archivo | Responsabilidad |
|---|---|---|
| Model | `GatoResponse.kt` | Representa la respuesta JSON de la API. |
| Model | `GatoApi.kt` | Representa los datos utilizados por la interfaz. |
| Model | `EasterEggEstado.kt` | Define los estados de carga, resultado y error. |
| Repository | `CatApiService.kt` | Define los endpoints mediante anotaciones Retrofit. |
| Repository | `CatRepository.kt` | Realiza solicitudes y transforma respuestas. |
| ViewModel | `EasterEggViewModel.kt` | Controla las diez pulsaciones, solicitudes y estados. |
| UI | `DialogoEasterEgg.kt` | Muestra fotografÃ­as, informaciÃ³n y consejos de salud. |
| Navigation | `AppNavHost.kt` | Detecta la combinaciÃ³n que activa el Easter Egg. |

Se utiliza **Retrofit y Gson** para las respuestas HTTP y JSON, **Kotlin Coroutines** para las operaciones asÃ­ncronas, **StateFlow** para el estado observable y **Coil 3** para cargar imÃ¡genes.

### ConfiguraciÃ³n

1. Obtener una API key desde https://thecatapi.com/.
2. Crear o abrir `local.properties` en la raÃ­z del proyecto.
3. Agregar la propiedad `CAT_API_KEY=TU_CLAVE_PERSONAL`.
4. Sincronizar Gradle.
5. Ejecutar KaijuApp en Android Studio.

`local.properties` estÃ¡ excluido del control de versiones y no debe subirse a GitHub.

La API key se incorpora en `BuildConfig` durante la compilaciÃ³n. Esta soluciÃ³n evita publicar la credencial en el cÃ³digo fuente, aunque no impide extraerla de un APK distribuido.

### CÃ³mo acceder

1. Iniciar sesiÃ³n con un usuario de prueba.
2. Abrir la pantalla CatÃ¡logo.
3. Presionar diez veces el botÃ³n **CatÃ¡logo** del menÃº inferior.
4. Esperar la respuesta de The Cat API.
5. Utilizar **Otro gato** para consultar otra fotografÃ­a.

El ViewModel evita solicitudes repetidas durante recomposiciones y conserva temporalmente la Ãºltima respuesta para reutilizarla cuando corresponda.

### Pruebas

Se implementaron pruebas unitarias en `CatRepositoryTest.kt` para comprobar:

| Prueba | Comportamiento esperado |
|---|---|
| `idVacioEsRechazado` | Rechaza un identificador vacÃ­o. |
| `consultaExitosaDevuelveGato` | Convierte una respuesta simulada HTTP 200 en un modelo `GatoApi`. |
| `falloConexionEsPropagado` | Propaga una excepciÃ³n de conexiÃ³n. |
| `respuestaVaciaEsRechazada` | Rechaza una respuesta sin imÃ¡genes. |

Comando para ejecutar las pruebas:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.example.kaiju.CatRepositoryTest"
```

AdemÃ¡s de estas pruebas automatizadas, se debe comprobar manualmente que el diÃ¡logo muestre una fotografÃ­a real, presente los errores de conexiÃ³n y permita reintentar despuÃ©s de recuperar internet.

### Evidencia visual

![Easter Egg de The Cat API en KaijuApp](docs/easter-egg.png)

### Consideraciones

- Requiere conexiÃ³n a internet para descargar nuevas fotografÃ­as.
- Los consejos de salud felina estÃ¡n almacenados localmente.
- La funcionalidad no modifica los productos ni movimientos de inventario.
- Las fallas de red se manejan sin cerrar inesperadamente la aplicaciÃ³n.
- La clave de API no se publica en el repositorio.

## Datos

Todos los productos, usuarios y movimientos son **ficticios** (el caso prohÃ­be usar datos reales de Kaiju o de personas). EstÃ¡n definidos en `repository/DatosDePrueba.kt` y se siembran en la base SQLite (`kaiju.db`) en el primer arranque; despuÃ©s, todo lo que se cree vive en la BD.




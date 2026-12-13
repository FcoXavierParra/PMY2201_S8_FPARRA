# PMY2201 · S8 Sumativa · Pancho's Pizzería

Aplicación Android (Kotlin + Jetpack Compose) para gestionar pedidos de una pizzería:
crear pedidos, seguirlos, compartirlos y recibir avisos. Es la base reutilizada y
extendida desde la S7 formativa.

Autor: FPARRA

---

## 1. Caso de negocio

**Pancho's Pizzería** recibe pedidos de clientes, valida datos y stock, asigna un
repartidor, hace seguimiento del envío y comparte la confirmación.

## 2. Decisiones tomadas

| # | Tema | Decisión | Motivo |
|---|------|----------|--------|
| D1 | Nombre del caso | **Pancho's Pizzería** (elegido por el estudiante) | La instrucción no lo fija explícitamente |
| D2 | Entidad adicional | **Repartidor** (`ServicioRepartidores`) | Permite asignar y liberar repartidores en el flujo "en camino" |
| D3 | Estado de UI | **LiveData** en los ViewModels | Coincide con lo ya construido en S7 |
| D4 | Permiso del ContentProvider | Permiso de **firma** (`com.example.pizzeria.permission.LEER_PEDIDOS`, `protectionLevel="signature"`) | Solo la propia app puede leer los pedidos |
| D5 | Receptor de Wi-Fi | **Registrado dinámicamente** en `MainActivity` (`onStart`/`onStop`) usando `EXTRA_NETWORK_INFO`, con fallback a `ConnectivityManager` | Los receptores de cambio de red no pueden declararse en el manifest desde Android 7 |
| D6 | Pantallas | **Cinco Activities**: `MainActivity` (inicio), `PedidosActivity`, `NuevoPedidoActivity` (formulario), `ClientesActivity`, `ConfirmacionPedidoActivity` (deep link). La propuesta hablaba de cuatro; se añadió `ClientesActivity` para el registro de clientes que ya existía en S7 | Separa las responsabilidades principales y reutiliza lo de S7 |
| D7 | Persistencia | En memoria, compartida mediante `ContenedorCompartido` (singleton manual) | Sin base de datos; la rúbrica se centra en componentes |
| D8 | Servicio de seguimiento | Servicio **foreground** (`dataSync`) que simula la llegada tras **15 s** y notifica | Demostrar ciclo de vida del servicio sin esperar tiempos reales largos |
| D9 | Reglas de pedido | Máximo **10 unidades** por pedido (sin importar el producto) y **stock** validado; todo o nada | Evita pedidos parciales |
| D10 | Validaciones del formulario | Mensajes específicos (p. ej. "Correo no válido, ej. nombre@correo.cl", "Solo quedan N unidades de X") | Mejor experiencia y verificable en pruebas |
| D11 | Retroalimentación de S7 | **No se espera** la retroalimentación del docente para avanzar (indicación del estudiante) | Avance continuo; los ajustes se incorporarán cuando llegue |
| D12 | Simulación de avisos | El servicio registra sus avisos en `avisos` (seam de prueba) además de notificar | Permite testear la secuencia de eventos sin depender de la UI del sistema |
| D14 | Receivers de la guía del profesor | Se integran **batería baja** (`BateriaReceiver`), **modo avión** (`AvionReceiver`) y **cambio de hora** (`HoraReceiver`) en Inicio, registrados dinámicamente en `onStart` y dados de baja en `onStop`. El **tema oscuro** ya lo cubre `PizzeriaTheme` con `isSystemInDarkTheme()`, y la **conectividad** la cubre `ConectividadReceiver`; no se duplican | Muestran estado real del equipo en la pantalla de inicio sin añadir `configChanges` al manifest (la guía lo exige para el modo oscuro y recrea la Activity) |
| D13 | Inyección en ViewModels | Los ViewModels reciben sus servicios **por constructor, sin valor por defecto**; `FabricaViewModels` (`ui/`) los construye a partir de un `Contenedor` y cada Activity la usa con `by viewModels { }` | Cumple DIP (retroalimentación S7) y permite probar los ViewModels con repositorios simulados. Solo las Activities referencian `ContenedorCompartido` |

## 3. Arquitectura y mapa de capas

```
PizzeriaApp/
├── datos/        Modelo de dominio y servicios (JVM puro)
│   ├── modelo/       Pedido (máquina de estados), Cliente, Producto, Repartidor
│   ├── servicio/     ServicioPedidos, ServicioClientes, ServicioRepartidores
│   └── datos/        Contenedor, ContenedorCompartido, DatosIniciales (catálogo y semilla)
├── utilidades/   Formato de moneda/fecha y validaciones (JVM puro)
├── ui/           Compose + ViewModels (sin dependencia de Activities)
│   ├── FormularioPedido.kt, NuevoPedidoViewModel.kt, PedidosViewModel.kt
│   ├── ClientesViewModel.kt, ConfirmacionViewModel.kt, InicioViewModel.kt, FormularioRepartidor.kt
│   ├── FabricaViewModels.kt   ViewModelProvider.Factory: crea los ViewModels con sus dependencias
│   ├── pantallas/    InicioScreen, NuevoPedidoScreen, PedidosScreen, ClientesScreen, ConfirmacionScreen
│   ├── componentes/Componentes.kt   CampoTexto, FilaPedido, ColumnaAdaptable
│   └── theme/        Color, Theme, Type
└── app/          Android: Activities, Service, BroadcastReceiver, ContentProvider
    ├── MainActivity.kt               Inicio + receptor Wi-Fi + permiso de notificaciones
    ├── PedidosActivity.kt            Listado, acciones y compartir
    ├── NuevoPedidoActivity.kt        Formulario de pedido
    ├── ClientesActivity.kt           Registro de clientes
    ├── ConfirmacionPedidoActivity.kt Deep link pizzeria://pedido/{id}
    ├── Compartir.kt                  Intent implícito ACTION_SEND con createChooser
    ├── servicios/SeguimientoService.kt
    ├── receptores/ConectividadReceiver.kt  Wi-Fi (registro dinámico)
    ├── receptores/BateriaReceiver.kt       Batería baja / recuperada
    ├── receptores/AvionReceiver.kt         Modo avión activado / desactivado
    ├── receptores/HoraReceiver.kt          Reloj de Inicio (TIME_TICK, cambio de hora y zona)
    └── proveedor/PedidosProvider.kt  Solo lectura, protegido por permiso de firma
```

Nota: en `datos/`, `utilidades/` y `app/` los archivos están bajo `com/example/pizzeria/` (subcarpetas `modelo/`, `servicio/`, `repositorio/`, `datos/`, `utils/` según corresponda).
```

Dependencias: `app → ui → datos`, `ui → utilidades`, `datos → (nada)`.

## 4. Componentes Android cubiertos

| Componente | Archivo | Evidencia de funcionamiento |
|------------|---------|-----------------------------|
| Activities + Intent explícito | `MainActivity`, `PedidosActivity`, … | E3, E4, E4b, pruebas `NavegacionTest` |
| Service (foreground, dataSync) | `servicios/SeguimientoService.kt` | E7-dumpsys-notificacion.txt, E7b, `SeguimientoServiceTest` |
| BroadcastReceiver (Wi-Fi) | `receptores/ConectividadReceiver.kt` | E8-wifi-receiver-log.txt |
| BroadcastReceiver (batería, modo avión, hora) | `receptores/BateriaReceiver.kt`, `AvionReceiver.kt`, `HoraReceiver.kt` | Pendiente: captura de Inicio con batería baja y modo avión (`adb shell dumpsys battery set level 10`, `adb shell cmd connectivity airplane-mode enable`) |
| ContentProvider (solo lectura) | `proveedor/PedidosProvider.kt` | E9-content-provider.txt, `ContentProviderTest` |
| Intent implícito (compartir) | `Compartir.kt` | E10-intent-implicito-compartir.png |
| Intent-filter (deep link) | `AndroidManifest.xml` (`pizzeria://pedido`) | E6-intent-filter-confirmacion.png |

## 5. Cómo reproducir

Requisitos: JDK 21, Android SDK con API 37, un emulador (se usó Pixel_4).

```bash
# Pruebas JVM (datos, utilidades, ui)
./gradlew :datos:test :utilidades:test :ui:testDebugUnitTest

# Pruebas instrumentadas (requiere emulador o dispositivo encendido)
./gradlew :app:connectedDebugAndroidTest

# Instalar y abrir
./gradlew :app:installDebug
adb shell pm grant com.example.pizzeria android.permission.POST_NOTIFICATIONS
adb shell am start -n com.example.pizzeria/.MainActivity
```

Verificaciones por adb usadas en la evidencia:

```bash
# Intent-filter (deep link)
adb shell am start -a android.intent.action.VIEW -d "pizzeria://pedido/1001"

# Servicio: notificaciones activas
adb shell dumpsys notification | grep seguimiento_pedidos

# Receptor Wi-Fi: alternar Wi-Fi y revisar log
adb shell svc wifi disable; adb shell svc wifi enable
adb logcat -d | grep ConectividadReceiver

# ContentProvider sin permiso (debe fallar con SecurityException)
adb shell content query --uri content://com.example.pizzeria.provider/pedidos
```

## 6. Resultados de validación

| Suite | Resultado |
|-------|-----------|
| JVM `datos` (ServicioPedidos 9, Clientes 3, Repartidores 3, Pedido 3) | 18 / 18 pasan |
| JVM `utilidades` (Formato, Validaciones) | 6 / 6 pasan |
| JVM `ui` (FormularioPedido 9, FormularioRepartidor 2) | 11 / 11 pasan |
| Instrumentadas `app` (Navegación 3, Formulario 4, Rotación 1, Flujo 1, Provider 1, Servicio 1) | 11 / 11 pasan (emulador Pixel 4, API 37; ver `E11-pruebas-instrumentadas.txt`) |
| Pantalla de tamaño tableta (simulada, 1600×2560 a 240 dpi, con `adb shell wm`) | Inicio y Pedidos se muestran correctamente (E12, E13) |

Errores reales encontrados por las pruebas y corregidos:

- La regla de **tope de 10 unidades** no se validaba si no había producto seleccionado; se reordenaron las validaciones y se añadió prueba unitaria.
- El **receptor Wi-Fi** no veía el estado conectado con `ConnectivityManager` en el momento del broadcast; se usa `EXTRA_NETWORK_INFO`.
- La prueba de **notificación del servicio** era inestable (la app en segundo plano); se verifica la secuencia de avisos en la prueba y la notificación real se verifica con `dumpsys`.

## 7. Limitaciones conocidas

- La adaptación se verificó en el Pixel 4 y con un tamaño de tableta **simulado** en el mismo emulador (`adb shell wm size 1600x2560` y `wm density 240`). No se probó en un dispositivo físico ni en un segundo AVD.
- E1/E2 (capturas del explorador de archivos y de Android Studio) **no se generaron**.
- E7 (captura de la barra de notificaciones) resultó **no concluyente**: muestra una notificación del sistema. La evidencia válida es `E7-dumpsys-notificacion.txt`.
- Los datos son **en memoria**: se pierden al cerrar la app.
- La "llegada" del pedido es **simulada** (15 s), no proviene de un sistema de reparto real.
- `connectedAndroidTest` desinstala la app al terminar; para revisar manualmente hay que volver a instalar con `installDebug`.

## 8. Contenido de la carpeta `evidencias/`

- `E3-inicio.png` — pantalla de inicio
- `E4-pedidos-listado.png` — listado de pedidos
- `E4b-pedidos-en-camino.png` — pedido en camino con botones en una línea
- `E5-formulario-validacion.png` — mensaje de validación
- `E6-intent-filter-confirmacion.png` — deep link `pizzeria://pedido/{id}`
- `E7-notificacion-segundo-plano.png` — inconclusa (ver limitaciones)
- `E7-dumpsys-notificacion.txt` — notificaciones `seguimiento_pedidos` (id 1) y `Pedido #1001 llegó` (id 3001)
- `E7b-notificacion-llegada.png` — notificación de llegada
- `E8-wifi-receiver-log.txt` — "Wi-Fi conectada: 1 pedidos pendientes para sincronizar"
- `E9-content-provider.txt` — denegación sin permiso y prueba con permiso
- `E10-intent-implicito-compartir.png` — hoja de compartir con el texto del pedido
- `E3-inicio-pancho.png` — pantalla de inicio con el nombre "Pancho's Pizzería" (reemplaza a E3 en la entrega)
- `E4-pedidos-pancho.png` — listado con el pedido #1001 pendiente
- `E4b-pedidos-en-camino-pancho.png` — pedido #1001 en camino con el aviso
- `E7-notificacion-llegada-pancho.png` — notificación "Pedido #1001 llegó" en la barra de notificaciones
- `E8b-bateria-baja-pancho.png` — banner de batería baja en Inicio (`BateriaReceiver`)
- `E8c-modo-avion-pancho.png` — banner de modo avión en Inicio (`AvionReceiver`)
- `E11-pruebas-instrumentadas.txt` — salida de `connectedDebugAndroidTest`: 11 pruebas, 0 fallos
- `E12-tableta-inicio-pancho.png` — Inicio con tamaño de tableta simulado
- `E13-tableta-pedidos-pancho.png` — Pedidos con tamaño de tableta simulado
- `video-recorrido/` — 11 cuadros del video de recorrido completo (de 0:00 a 2:08)

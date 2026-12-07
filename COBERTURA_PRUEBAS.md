# Pruebas unitarias y cobertura

## Resultado comprobado

Fecha del resultado verificado: 06/12/2026. Tarea: `:app:verificarCobertura`.

| Medida | Resultado |
| --- | ---: |
| Pruebas JUnit ejecutadas | 115 |
| Fallos / errores / omitidas | 0 / 0 / 0 |
| Líneas de lógica cubiertas | 1563 |
| Líneas de lógica medidas | 1660 |
| Cobertura de líneas | **94,16 %** |
| Ramas de lógica cubiertas | 775 de 942 |
| Cobertura de ramas | **82,27 %** |
| Mínimo exigido por la tarea | 80 % en líneas y ramas |

Los porcentajes son `1563 / 1660 × 100` para líneas y `775 / 942 × 100` para ramas. No se calculan contando pruebas ni archivos. El HTML/XML de JaCoCo y el registro de Gradle son la evidencia; este documento explica la medición y no reemplaza esos informes.

## Ejemplo ya generado para revisar

En la raíz del proyecto, junto a `app`, la carpeta **[pruebas/](pruebas/README.md)** contiene una ejecución completa realizada el **06/12/2026 a las 20:48**. Se conserva como ejemplo ya ejecutado, con sus informes y registro, para que el docente pueda consultarlo sin depender únicamente de esta explicación.

| Evidencia incluida | Enlace |
| --- | --- |
| Informe HTML de JaCoCo | [Abrir cobertura](pruebas/actual/jacoco/html/index.html) |
| Informe HTML de JUnit | [Abrir resultados](pruebas/actual/junit/index.html) |
| Contadores de cobertura XML | [informeCobertura.xml](pruebas/actual/jacoco/informeCobertura.xml) |
| Resumen con fecha y porcentajes | [resumen.json](pruebas/actual/resumen.json) |
| Registro de ejecución | [ejecucion.log](pruebas/actual/ejecucion.log) |
| Todos los informes empaquetados | [evidencia-cobertura.zip](pruebas/actual/evidencia-cobertura.zip) |

La carpeta `pruebas/` no está excluida por el `.gitignore` actual y debe incluirse en el commit y push. GitHub puede mostrar el HTML como código: descargar el repositorio o extraer el ZIP completo y abrir el `index.html` en un navegador. El ejemplo acredita la ejecución indicada; para obtener el resultado del código modificado hay que volver a ejecutar el script.

## Qué se mide

La selección está declarada en `app/build.gradle.kts`, variable `clasesLogica`:

- Todos los ViewModels y UiState, incluido el controlador de ubicaciones.
- Repositorios activos de oportunidades, catálogos, usuarios, ubicaciones y evidencias.
- Cliente de red, sesión, adaptadores y copia remota en memoria.
- Validaciones, filtros, fechas, recordatorios y utilidades de imágenes. Una línea no ejecutada de estos archivos sigue contando como descubierta.

Se excluyen las pantallas y componentes Compose (presentación), código generado por Android/Room y `data/base` junto con los repositorios `*LocalRepository`, conservados como implementación histórica que la app ya no usa. Las pruebas instrumentales de Room siguen separadas en `androidTest` y no se contabilizan como pruebas unitarias JVM.

El umbral del 80 % se aplica por separado a **líneas y ramas** del conjunto declarado. Los dos límites deben pasar. Esta medición no afirma un 100 % de la app, cobertura de interfaz ni del servidor SQL. Se mantiene la misma selección de clases que en la primera medición: el aumento de ramas se consiguió añadiendo casos, sin retirar lógica del informe.

## Estudiar y demostrar las pruebas de UI

El 06/12/2026 se separaron nueve archivos de pruebas de UI: el total pasó de 94 a 115 casos. Se conservaron los escenarios, sin cambiar el código de producción, las pruebas de data/utils ni el alcance de JaCoCo. La cantidad de casos no es el porcentaje de cobertura. No se necesita regenerar el APK por cambios exclusivos en src/test.

Los comentarios del código explican preparación, acción y comprobación. BaseBackendTest también está comentado: prepara una API ficticia antes de cada caso y limpia sus datos y ViewModels al terminar. Los tests no escriben en MySQL real.

- `@Test`: método independiente que JUnit puede ejecutar con el triángulo verde.
- `runBlocking`: permite realizar llamadas suspendidas dentro del test.
- `conservar(...)`: registra el ViewModel para liberarlo después del caso.
- `vm.uiState.value`: estado que la pantalla leería; aquí no se abre el emulador.
- `assertEquals(esperado, obtenido)`: compara ambos valores.
- `assertTrue`, `assertFalse`, `assertNull`: comprueban condiciones o ausencia de valor.
- `coEvery ... returns/throws`: MockK simula una respuesta o un fallo; no se cambia el servidor real.

### Casos separados para exponer

Rutas relativas a `app/src/test/java/com/agencia/atenas/ui/`:

**catalogos/CatalogoViewModelTest.kt**

```text
rechazaOrganizacionSinNombre()
guardaOrganizacionYLimpiaFormulario()
limpiaComunaAlCambiarRegion()
rechazaContactoSinOrganizacionValida()
guardaContactoAsociadoAOrganizacion()
conservaBorradorYPermiteReintentarTrasError()
```

**catalogos/HistorialCatalogoViewModelTest.kt**

```text
cargaHistorialDelContacto()
cargaHistorialDeLaOrganizacion()
informaCuandoElRegistroNoExiste()
```

**inicio/InicioViewModelTest.kt**

```text
muestraResumenYEjecutivosDisponibles()
asignaResponsableYActualizaLaOportunidad()
informaErrorSiFallaLaAsignacion()
```

**login/LoginViewModelTest.kt**

```text
rechazaUsuarioYContrasenaVacios()
informaCredencialesIncorrectasSinNavegar()
conservaUsuarioSiFallaLaConexion()
iniciaSesionLimpiaContrasenaYActualizaDatos()
```

**oportunidades/detalle/DetalleViewModelTest.kt**

```text
validaYGuardaGestionSinProximaAccion()
exigeDatosAlProgramarUnaProximaAccion()
limpiaLaProgramacionAlDesactivarla()
guardaGestionConProximaAccion()
preparaYResuelvePendienteSinPerderBorrador()
conservaGestionSiFallaElGuardado()
cambiaEstadoYConservaElAnteriorSiEsRechazado()
informaErroresDeCargaYOportunidadNoDisponible()
```

**oportunidades/formulario/CrearViewModelTest.kt**

```text
rechazaFormularioInvalidoSinEnviarDatos()
cargaOportunidadYConservaCambiosDelBorrador()
guardaEdicionEliminandoEspaciosSobrantes()
relacionaCatalogosYEnviaLosCamposDelFormulario()
informaErroresDeCargaYConservaBorradorAlGuardar()
```

**oportunidades/lista/ListaViewModelTest.kt**

```text
cargaOportunidadesYActualizaFiltros()
limpiaFiltrosSinEliminarOportunidades()
impideAlEjecutivoFiltrarPorOtroResponsable()
```

**oportunidades/resultado/ResultadoViewModelTest.kt**

```text
rechazaResultadoIncompleto()
conservaBorradorSiFallaElGuardado()
guardaIndicadoresLimpiaFormularioYActualizaEstado()
```

**perfil/PerfilViewModelTest.kt**

```text
muestraUsuarioYOportunidadesVisibles()
actualizaPerfilYContadorCuandoCambianLosDatos()
limpiaPerfilAlCerrarSesion()
```

Para demostrar un caso: explicar su nombre, señalar los datos de preparación, ejecutar con el triángulo y leer sus comprobaciones. Si el profesor cambia una condición, ejecutar el caso relacionado y explicar el fallo antes de corregirlo. Un test verde verifica sus comprobaciones; no demuestra por sí solo todo el funcionamiento de la aplicación.

## Carpeta de pruebas

La ruta de test replica el paquete de producción, siguiendo la organización de la página 5 de la guía del profesor. Dentro de `app/src/test/java/com/agencia/atenas/`:

```text
atenas/
├── apoyo/
│   └── BaseBackendTest.kt
├── data/
│   ├── catalogos/CatalogoRepositoryTest.kt
│   ├── evidencias/EvidenciaRepositoryTest.kt
│   ├── oportunidades/
│   │   ├── OportunidadRepositoryTest.kt
│   │   └── TransicionesEstadoTest.kt
│   ├── red/
│   │   ├── AdaptadoresBackendTest.kt
│   │   ├── AdaptadoresOpcionalesTest.kt
│   │   ├── ClienteAtenasTest.kt
│   │   ├── DatosRemotosTest.kt
│   │   └── PerfilApiTest.kt
│   ├── ubicaciones/
│   │   ├── RegionDtoTest.kt
│   │   ├── UbicacionesIncompletasTest.kt
│   │   └── UbicacionesRepositoryTest.kt
│   └── usuarios/UsuarioRepositoryTest.kt
├── ui/
│   ├── catalogos/
│   │   ├── CatalogoViewModelTest.kt
│   │   └── HistorialCatalogoViewModelTest.kt
│   ├── evidencias/EvidenciaViewModelTest.kt
│   ├── inicio/InicioViewModelTest.kt
│   ├── login/LoginViewModelTest.kt
│   ├── oportunidades/
│   │   ├── detalle/DetalleViewModelTest.kt
│   │   ├── formulario/CrearViewModelTest.kt
│   │   ├── lista/
│   │   │   ├── ListaUiStateTest.kt
│   │   │   └── ListaViewModelTest.kt
│   │   └── resultado/ResultadoViewModelTest.kt
│   ├── perfil/PerfilViewModelTest.kt
│   └── ubicaciones/UbicacionesFormularioTest.kt
├── utils/
│   ├── fechas/
│   │   ├── AlertasEventoTest.kt
│   │   ├── FechasCalendarioTest.kt
│   │   └── RecordatoriosTest.kt
│   └── validacion/
│       ├── ValidacionesTest.kt
│       ├── ValidarCatalogoTest.kt
│       ├── ValidarOportunidadLimitesTest.kt
│       └── ValidarResultadoTest.kt
└── ExampleUnitTest.kt
```

`BaseBackendTest` es un apoyo compartido, no una prueba adicional: simula las respuestas de la API, proporciona datos ficticios y limpia únicamente los archivos temporales creados por cada caso. Los repositorios y ViewModels se ejecutan realmente. Las pruebas de coordinación de cámara simulan el repositorio de archivos, mientras otras pruebas comprueban ese repositorio real con archivos temporales.

Casos cubiertos: validación antes de enviar, guardado y edición, campos completos, relación organización/contacto, filtros por rol, perfil, login correcto/incorrecto, errores de conexión, conservación de borradores, seguimiento libre, próxima acción opcional, resolución enlazada, asignación, errores HTTP, respuesta vacía, cambio de sesión, recarga fallida tras una escritura confirmada, fotos confirmadas/canceladas/vacías y rechazo de rutas ajenas.

Los nuevos casos de ramas incluyen relaciones ausentes y no coincidentes, valores JSON nulos, IDs obligatorios ausentes, límites enteros, nombres y textos máximos, costes inválidos, horarios del mismo día o de varios días, límites de teléfonos y cantidades, filas incompletas de ubicaciones y actualización/cierre del perfil.

## Repetir y entregar

Desde PowerShell, en la raíz que contiene `gradlew.bat`:

```powershell
.\medir-cobertura.ps1
```

Si el JDK está en otra ruta:

```powershell
.\medir-cobertura.ps1 -Jdk 'C:\ruta\al\jdk'
```

Se necesita el SDK configurado y acceso a las dependencias en la primera ejecución. No se necesita emulador, backend encendido ni base de datos. JUnit 4 ejecuta; MockK simula dependencias; coroutines-test controla el dispatcher principal; JaCoCo 0.8.16 instrumenta y mide. Los valores predeterminados de las clases Android en las pruebas JVM permiten llamadas como Log; no demuestran el funcionamiento de hardware Android.

`medir-cobertura.ps1` vuelve a lanzar las pruebas JUnit y la medición JaCoCo mediante `:app:verificarCobertura`, comprueba el mínimo del 80 % en líneas y ramas y exporta una carpeta nueva. Se ejecuta directamente en la raíz de este proyecto; los informes se generan en `app/build/reports/` y se exportan a **`pruebas/FECHA-HORA/`**:

| Archivo | Para qué sirve |
| --- | --- |
| `jacoco/html/index.html` | Resumen y detalle por paquete, clase y línea |
| `jacoco/informeCobertura.xml` y `.csv` | Contadores de cobertura verificables |
| `junit/index.html` | Casos ejecutados y sus resultados |
| `resultados-junit/TEST-*.xml` | Evidencia de pruebas aprobadas |
| `ejecucion.log` | Resultado de Gradle y comprobación del umbral |
| `resumen.json` | Fecha, cantidad de pruebas y cobertura medida |
| `evidencia-cobertura.zip` | Paquete para entregar con todos los informes |

Abrir el HTML dentro de su carpeta o extraer el ZIP completo para conservar enlaces y estilos. La salida actual está fuera de `output`, en `pruebas/`, para poder incluirla en el repositorio. El ejemplo guardado no se sobrescribe: las nuevas ejecuciones van dentro de `pruebas/`. Gradle puede reutilizar tareas sin cambios; si se requiere forzar su ejecución, usar `:app:verificarCobertura --rerun-tasks` desde la raíz. Los resultados reflejan la versión probada: repetir después de cambiar la lógica.

Las tareas Gradle disponibles son `:app:informeCobertura` y `:app:verificarCobertura`. La segunda depende de JUnit y del informe, y falla si la proporción de líneas o de ramas cubiertas baja del 80 %. Se puede ejecutar una prueba con el triángulo de Android Studio, utilizar Gradle desde la raíz o generar y exportar la cobertura con el script. Todo se ejecuta en este proyecto; no se crean otras copias ni se borran carpetas.



# Agencia Atenas

Aplicación Android académica para gestionar oportunidades y activaciones comerciales: organizaciones, contactos, eventos, responsables, seguimientos y resultados. La app consulta y guarda los datos mediante Retrofit y un backend Spring Boot conectado a MySQL. Se utilizan datos ficticios para la demostración.

**Documentación actualizada: 06/12/2026.** Código Android compilado y evidencia de **115 pruebas aprobadas**, con **94,16 % de líneas** y **82,27 % de ramas** cubiertas. APK release regenerado, versión **1.0.1**, con firma digital verificada.

## Contenido

- [Funcionalidades](#funcionalidades)
- [Interfaz](#interfaz)
- [Arquitectura y tecnologías](#arquitectura-y-tecnologías)
- [Endpoints utilizados](#endpoints-utilizados)
- [Pasos para ejecutar](#pasos-para-ejecutar)
- [Pruebas unitarias y cobertura](#pruebas-unitarias-y-cobertura)
- [APK release y firma](#apk-release-y-firma)
- [Problemas frecuentes](#problemas-frecuentes)
- [Evidencias de entrega](#evidencias-de-entrega)

## Integrantes y repositorios

- **Omar Martínez**
- **Rodrigo Vivez**

| Proyecto | Repositorio |
| --- | --- |
| Aplicación Android | [rodrigo-vives/AgenciaAtenas](https://github.com/rodrigo-vives/AgenciaAtenas) |
| Backend Spring Boot | [ommartineza-source/agenciaAtenas_backend](https://github.com/ommartineza-source/agenciaAtenas_backend) |

Cada repositorio mantiene el código de su componente y su historial de colaboración. Este README documenta la aplicación Android y cómo conectarla con el backend.

## Funcionalidades

- Inicio de sesión y cierre de sesión, con roles de supervisor y ejecutivo comercial.
- Inicio con resumen, próximos eventos, acciones pendientes y gestiones atrasadas.
- Oportunidades: consulta, creación, edición, búsqueda y filtros combinables por estado, prioridad, tipo, ubicación, organización, responsable y fechas.
- Detalle de oportunidad, cambios de estado y panel de supervisor para asignar responsables.
- Historial de asignaciones legible: muestra nombres de usuario, por ejemplo `admin → ejecutivo1`, en lugar de IDs numéricos cuando están disponibles.
- Registro y consulta de organizaciones y contactos; consulta de sus historiales relacionados.
- Registro de gestiones, próxima acción opcional y resolución de tareas enlazada con su historial.
- Resultados de activación con fecha, evaluación, observaciones e indicadores opcionales.
- Perfil con información de la cuenta y número de oportunidades visibles.
- Regiones y comunas obtenidas de una API externa, con reintento y entrada manual alternativa.
- Fotografías mediante la cámara externa, almacenamiento privado, vista previa y ampliación.
- Apertura del calendario nativo con datos del evento para que el usuario confirme su guardado.

Los formularios validan datos obligatorios, formatos, longitudes, cantidades y fechas. El supervisor tiene acceso a la cartera completa; el ejecutivo solo a las oportunidades autorizadas por el backend. El cierre o descarte de una oportunidad se representa mediante su estado; la interfaz no ofrece borrado físico de registros.

## Interfaz

La identidad visual utiliza encabezados azul marino, acciones en verde petróleo, tarjetas claras y colores de estado. La barra inferior conecta Inicio, Oportunidades, Organizaciones y Contactos; el avatar abre Mi perfil. Los formularios agrupan los datos y mantienen la acción de guardar en la parte inferior.

| Inicio | Formulario de organización |
| --- | --- |
| <img src="docs/evidencias/inicio-actual.png" alt="Inicio con resumen comercial y navegación inferior" width="300"> | <img src="docs/evidencias/formulario-organizacion-actual.png" alt="Formulario con selectores de región y comuna y botón de guardar" width="300"> |

Las capturas muestran datos ficticios de la instalación de demostración. Los contadores y nombres dependen de los registros del servidor.

Los colores se definen en [Color.kt](app/src/main/java/com/agencia/atenas/ui/theme/Color.kt): `ColorPrincipal` controla el acento; `FondoEncabezado`, `FondoPantalla` y `FondoTarjeta` controlan las superficies. `BotonGeneral`, `BotonTexto` y `BotonContorno` agrupan botones equivalentes. [Theme.kt](app/src/main/java/com/agencia/atenas/ui/theme/Theme.kt) aplica la paleta; [Type.kt](app/src/main/java/com/agencia/atenas/ui/theme/Type.kt) define tipografía y [Medidas.kt](app/src/main/java/com/agencia/atenas/ui/theme/Medidas.kt) las formas compartidas.

## Arquitectura y tecnologías

```text
Pantallas Compose → ViewModel / StateFlow → Repository → Retrofit
                                                          ↓
                                              API Spring Boot → MySQL
```

La API propia se implementa en un backend monolítico con controladores y servicios separados por dominio. Los datos se relacionan mediante IDs en cinco tablas: `usuarios`, `organizaciones`, `contactos`, `oportunidades` y `seguimientos`; esta última también contiene resultados e indicadores de activación.

Android utiliza Kotlin, Jetpack Compose, Material 3, Navigation, ViewModel, StateFlow, coroutines y Retrofit 3.0.0. Configuración actual: `applicationId = com.agencia.atenas`, `minSdk = 24`, `compileSdk/targetSdk = 37`, `versionCode = 1` y `versionName = 1.0.1`. El backend utiliza Spring Boot, Java 17 y MySQL.

`DatosRemotos` comparte una copia en memoria: se actualiza después de guardar, al volver a la app y periódicamente cada 15 segundos con la sesión abierta. No utiliza WebSockets. La autenticación HTTP Basic se conserva solo en memoria y no se envía al servicio externo. El backend comprueba los permisos en cada solicitud.

La base Room versión 5 y los repositorios `*LocalRepository` se conservan como implementación histórica, pero ya no son la fuente de datos de la app. Las fotos actuales se guardan en `filesDir/evidencias_backend/ID/`; las anteriores permanecen en `filesDir/evidencias/ID/`. No se suben fotos a MySQL ni se mezclan ambas carpetas.

| Componente | Responsabilidad |
| --- | --- |
| Screen | Dibuja la interfaz y comunica las acciones del usuario. |
| ViewModel / UiState | Conserva el estado de pantalla y coordina validación, carga y guardado. |
| Repository | Accede a los datos y coordina las operaciones del dominio. |
| Retrofit / DTO / adaptadores | Define llamadas HTTP y transforma las respuestas del backend. |
| Spring Boot / MySQL | Valida permisos y reglas del servidor y persiste los datos comerciales. |
| Archivos privados del dispositivo | Conservan las fotografías localmente entre ejecuciones; desinstalar la app elimina esos datos locales. |

| Carpeta de producción | Contenido |
| --- | --- |
| `app/src/main/java/com/agencia/atenas/ui/` | Pantallas, ViewModels y estados: login, inicio, catálogos, perfil, evidencias, ubicaciones y oportunidades. Colores en `ui/theme/Color.kt`. |
| `app/src/main/java/com/agencia/atenas/data/` | API, adaptadores, repositorios, modelos y Room histórico. |
| `app/src/main/java/com/agencia/atenas/utils/` | Sesión, validaciones, fechas e imágenes. |
| `app/src/test/java/com/agencia/atenas/` | Pruebas JVM organizadas en paquetes equivalentes a producción y apoyo compartido. |

### Archivos principales

Rutas relativas a `app/src/main/java/com/agencia/atenas/`:

| Para revisar o modificar | Archivo o carpeta |
| --- | --- |
| Rutas y barra de navegación | `ui/navegacion/Navegacion.kt` |
| Inicio y panel de supervisor | `ui/inicio/InicioScreen.kt`, `ui/inicio/SupervisorScreen.kt` |
| Lista, búsqueda y filtros | `ui/oportunidades/lista/ListaScreen.kt` |
| Crear y editar oportunidades | `ui/oportunidades/formulario/CrearScreen.kt` |
| Detalle y seguimiento | `ui/oportunidades/detalle/` |
| Organizaciones y contactos | `ui/catalogos/CatalogoScreen.kt` |
| Inicio de sesión y perfil | `ui/login/`, `ui/perfil/` |
| Componentes y formularios compartidos | `ui/componentes/` |
| URL del backend y cliente Retrofit | `data/red/PerfilApi.kt` |
| Endpoints comerciales y traducción de respuestas | `data/red/AgenciaApi.kt`, `data/red/AdaptadoresBackend.kt` |
| API externa y selectores de ubicación | `data/ubicaciones/`, `ui/ubicaciones/` |

## Endpoints utilizados

### API propia: Spring Boot

Base desde el emulador Android: **`http://10.0.2.2:8080/`**, definida en `data/red/PerfilApi.kt`. Desde la computadora anfitriona: `http://127.0.0.1:8080/`. Las rutas siguientes requieren autenticación Basic; el servidor aplica restricciones por rol.

| Método | Ruta | Uso desde Android |
| --- | --- | --- |
| GET | `/api/perfil` | Validar credenciales y consultar la cuenta actual. |
| GET | `/api/usuarios` | Consultar cuentas y responsables; acceso de supervisor. |
| GET | `/api/organizaciones` | Listar organizaciones. |
| POST | `/api/organizaciones` | Registrar una organización. |
| GET | `/api/contactos` | Listar contactos. |
| POST | `/api/contactos` | Registrar un contacto asociado a una organización. |
| GET | `/api/oportunidades` | Consultar oportunidades autorizadas. |
| GET | `/api/oportunidades/{id}` | Consultar el detalle y comprobar acceso actual. |
| POST | `/api/oportunidades` | Crear una oportunidad. |
| PATCH | `/api/oportunidades/{id}` | Editar sus datos. |
| PATCH | `/api/oportunidades/{id}/estado` | Cambiar el estado. |
| PATCH | `/api/oportunidades/{id}/responsable` | Asignar o reasignar responsable. |
| GET | `/api/oportunidades/{id}/seguimientos` | Consultar historial, tareas y resultados. |
| POST | `/api/oportunidades/{id}/seguimientos` | Registrar una gestión, resolver un pendiente o guardar una activación. |

El contrato Android está en `data/red/AgenciaApi.kt` y `data/red/PerfilApi.kt`. Los cuerpos JSON usan los nombres que espera el backend; los adaptadores conservan valores opcionales como `null`. Los resultados se registran con `tipo_registro = ACTIVACION`; las gestiones con `tipo_registro = GESTION`. Una escritura confirmada no se considera fallida si posteriormente falla solo la recarga, para evitar duplicados al reintentar.

### API externa: regiones y comunas de MINVU

Servicio público DPA consumido mediante un cliente Retrofit separado, sin credenciales de Agencia Atenas:

- **Base:** `https://geoide.minvu.cl/server2/rest/services/INFORMACION_EXTERNA/DPA/FeatureServer/`
- **Método y ruta:** `GET 5/query`
- **Parámetros:** `where=1%3D1`, `outFields=CUT_REG,REGION,CUT_COM,COMUNA`, `returnGeometry=false`, `f=json`.
- **Uso visual:** selectores de región y comuna en oportunidades y organizaciones. Cambiar de región limpia la comuna; editar conserva los nombres ya guardados.
- **Errores:** permite reintentar o introducir la ubicación manualmente. No modifica tablas ni registros por consultar el servicio.
- **Código:** `data/ubicaciones/` y `ui/ubicaciones/`.
- **Referencia:** [capas del servicio MINVU](https://geoide.minvu.cl/server2/rest/services/INFORMACION_EXTERNA/DPA/FeatureServer/layers).

## Pasos para ejecutar

### 1. Preparar el backend y MySQL

1. Obtener el [repositorio del backend](https://github.com/ommartineza-source/agenciaAtenas_backend) y abrir su carpeta que contiene `pom.xml` en un IDE Java.
2. Usar Java 17 o compatible y resolver las dependencias Maven. Iniciar MySQL, normalmente en el puerto 3306.
3. Configurar la conexión en `src/main/resources/application.properties` o con las variables `ATENAS_DB_HOST`, `ATENAS_DB_PORT`, `ATENAS_DB_NAME`, `ATENAS_DB_USER` y `ATENAS_DB_PASSWORD`. El nombre predeterminado es `agencia_atenas`; cada equipo debe utilizar sus propias credenciales de MySQL.
4. Ejecutar `BackendApplication` desde el IDE o `mvn spring-boot:run` desde la carpeta del backend con Maven configurado. La inicialización SQL utiliza `src/main/resources/schema.sql`; el usuario de MySQL debe tener los permisos necesarios.
5. Para una base nueva de demostración, cargar una vez `usuarios-demo.sql` y después `datos-demo.sql`, disponibles en `src/main/resources/`, sobre esa misma base. Evitar repetir la carga de usuarios sobre cuentas existentes. No usar datos reales.
6. Mantener el backend escuchando en el puerto 8080 y MySQL encendido durante la demostración. Puede comprobarse `GET /api/perfil` desde `http://127.0.0.1:8080/` con una cuenta de prueba y autenticación Basic.

### 2. Ejecutar desde Android Studio

1. Abrir la carpeta de este proyecto que contiene `settings.gradle.kts` y `gradlew.bat`.
2. Utilizar el JDK incluido en Android Studio e instalar el SDK 37. Sincronizar las dependencias; la primera vez requiere internet.
3. Iniciar un emulador Android. `10.0.2.2` representa la computadora anfitriona desde el emulador; no es la dirección para un teléfono físico.
4. Seleccionar el módulo `app`, la variante `debug` y ejecutar con **Run**. El backend y MySQL deben seguir encendidos.
5. En dispositivos donde se exija, conceder acceso a red local. En el emulador de desarrollo se puede utilizar:

```powershell
adb shell pm grant com.agencia.atenas android.permission.ACCESS_LOCAL_NETWORK
```

Si PowerShell no reconoce `adb`, usar el ejecutable instalado por Android Studio:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell pm grant com.agencia.atenas android.permission.ACCESS_LOCAL_NETWORK
```

La configuración de red de demostración existe tanto en `src/debug` como en `src/release`: permite HTTP exclusivamente para `10.0.2.2`, con `includeSubdomains="false"`. En un teléfono físico hay que adaptar la dirección y la configuración de red; el APK actual está preparado para la demostración en emulador con servidor local.

### 3. Cuentas de demostración

Disponibles cuando se han cargado los usuarios ficticios del backend:

| Usuario | Contraseña de demostración | Rol |
| --- | --- | --- |
| `admin` | `1234` | Supervisor comercial |
| `ejecutivo1` | `1234` | Ejecutivo comercial |
| `ejecutivo2` | `1234` | Ejecutivo comercial |
| `ejecutivo3` | `1234` | Ejecutivo comercial |

Son cuentas académicas, no credenciales de MySQL ni de firma. El login no crea usuarios locales. Si se han cambiado las cuentas del servidor, utilizar las credenciales vigentes de esa instalación.

## Pruebas unitarias y cobertura

JUnit 4 ejecuta las pruebas, MockK simula dependencias externas, `kotlinx-coroutines-test` controla los ViewModels y JaCoCo mide la lógica. Las pruebas están en `app/src/test/java/com/agencia/atenas/`, distribuidas en `ui`, `data`, `utils` y `apoyo`.

| Resultado verificado el 06/12/2026 | Medición |
| --- | --- |
| Pruebas aprobadas | **115**, sin fallos, errores ni omitidas |
| Cobertura de líneas | **94,16 %**: 1563 de 1660 |
| Cobertura de ramas | **82,27 %**: 775 de 942 |
| Umbral automático | **80 % en líneas y ramas**, comprobados por separado |

Se miden ViewModels, repositorios activos, sesión, adaptadores, validaciones, filtros, fechas, ubicaciones y utilidades. Se excluyen presentación Compose, código generado y Room histórico; el alcance está explicado en [COBERTURA_PRUEBAS.md](COBERTURA_PRUEBAS.md). No se afirma cobertura de la interfaz completa ni del servidor SQL.

Las pruebas de UI se reorganizaron para facilitar su estudio: nombres por comportamiento y comentarios de preparación, acción y comprobación. El [mapa de los casos para exponer](COBERTURA_PRUEBAS.md#estudiar-y-demostrar-las-pruebas-de-ui) permite localizar cada prueba. Este cambio solo afecta a las pruebas y no requiere regenerar el APK.

### Evidencia vigente

En la raíz, junto a `app`, está **[pruebas/](pruebas/README.md)**. Contiene un ejemplo completo de la ejecución del **06/12/2026 a las 20:48**, disponible para revisar sin ejecutar primero el proyecto:

- [Informe de cobertura JaCoCo](pruebas/actual/jacoco/html/index.html).
- [Resultados de pruebas JUnit](pruebas/actual/junit/index.html).
- [Resumen verificable](pruebas/actual/resumen.json) y [registro de Gradle](pruebas/actual/ejecucion.log).
- [ZIP con toda la evidencia](pruebas/actual/evidencia-cobertura.zip).

Esta carpeta no está excluida por el `.gitignore` actual: debe incluirse en el commit y push del equipo. Para visualizar los HTML, descargar el repositorio o extraer el ZIP completo y abrir `index.html` en el navegador; GitHub puede mostrar el código HTML en vez del informe renderizado. El ejemplo conserva su fecha y resultados; no sustituye volver a medir si cambia la lógica.

### Volver a ejecutar las pruebas y JaCoCo

Ejecutar desde PowerShell, junto a `gradlew.bat`:

```powershell
.\medir-cobertura.ps1
```

El script vuelve a lanzar JUnit y JaCoCo con `:app:verificarCobertura` directamente en este proyecto y exporta los informes a **`pruebas/FECHA-HORA/`**. Gradle puede reutilizar tareas si sus entradas no cambiaron. Los informes originales se generan en `app/build/reports/`. No crea otra copia del proyecto ni borra carpetas. No necesita emulador, backend ni MySQL; la primera ejecución puede descargar dependencias.

- `jacoco/html/index.html`: cobertura por paquete, clase y línea.
- `junit/index.html`: casos y resultados de las pruebas.
- `resumen.json`, XML y `ejecucion.log`: contadores y registro de ejecución.
- `evidencia-cobertura.zip`: paquete completo para consultar o entregar.

Cada ejecución del script crea una carpeta con su propia fecha. La evidencia vigente está enlazada arriba; las ejecuciones antiguas e incompletas se retiraron. Volver a medir después de modificar la lógica. El script comprueba el resultado real de Gradle, copia los informes con soporte para rutas largas de Windows y los empaqueta usando el JDK de Android Studio. No actualiza automáticamente los porcentajes ni los enlaces de la documentación.

Las pruebas de dispositivo están en `app/src/androidTest/`. Las integraciones reales son opcionales: `BackendCompletoTest` requiere `backend=true`, servidor y datos de prueba; `UbicacionesExternasTest` requiere `ubicaciones=true` e internet. Las pruebas unitarias anteriores simulan dependencias y no sustituyen la prueba funcional del APK firmado.

## APK release y firma

- **Ubicación del APK firmado:** [app/release/app-release.apk](app/release/app-release.apk).
- **Aplicación:** `com.agencia.atenas`.
- **Versión configurada del código:** `1.0.1`, código `1`.
- **Generación:** 03/12/2026 a las 00:36; tamaño de 11 411 838 bytes (aproximadamente 11,4 MB).
- **Firma comprobada:** `apksigner verify --verbose --print-certs` devuelve `Verifies`, un firmante y esquema v2 válido.
- **Evidencia de firma actual:** [verificación del 03/12/2026](docs/evidencias/verificacion-firma.txt).
- **SHA-256 del APK:** `78ea1c0d103c96ce972c6df455af8cbddaf3783bf87f50e297507bcaf2b239bc`.
- **Llave de demostración académica:** [agencia-atenas-release](<apk firmado y llave/agencia-atenas-release>), conservada con ese nombre sin extensión. La carpeta también incluye una copia del APK.

La firma se generó con el asistente de Android Studio: **Build → Generate Signed Bundle / APK → APK**, seleccionando la llave existente y la variante **release**. La configuración de compilación y versión está en [app/build.gradle.kts](app/build.gradle.kts). Actualmente la selección del keystore se hace en el asistente; no hay una configuración `signingConfigs` automatizada en Gradle. Ejecutar `assembleRelease` por sí solo no sustituye esa selección cuando la firma no está configurada.

Para repetir la generación, abrir ese asistente, elegir el mismo archivo de keystore, alias y contraseñas, seleccionar `release` y conservar el APK de salida. El alias utilizado es `atenas-key`; las contraseñas no se incluyen en este documento. Para una actualización, mantener `applicationId` y clave de firma y aumentar `versionCode`. Esta llave se destina a la entrega académica.

### Capturas del APK y de la llave

**APK release generado en Android Studio:**

![Archivo app-release.apk generado](docs/evidencias/apk-generado.png)

**Archivo de keystore creado para la firma:**

![Captura del archivo de la llave de firma](docs/evidencias/llave-generada.png)

Las capturas corresponden al proceso original de creación del APK y de la llave. La ubicación actual de la llave está enlazada arriba. La captura por sí sola no acredita la firma del APK nuevo: esa comprobación está en el registro actualizado de `apksigner`.

### Verificar e instalar el APK

Con Android SDK Build Tools y Platform Tools disponibles en la terminal, desde la raíz del proyecto:

```powershell
apksigner verify --verbose --print-certs .\app\release\app-release.apk
adb install -r .\app\release\app-release.apk
```

Si esos comandos no están en `PATH`, utilizar las rutas completas a `apksigner.bat` y `adb.exe` del SDK. Un APK `debug` firmado con otra clave no puede actualizarse directamente con esta firma `release`: utilizar un emulador de pruebas separado o una instalación compatible para conservar los datos existentes.

La firma del APK actual ya está comprobada. La prueba funcional de esta compilación release debe realizarse por separado: mantener el backend y MySQL encendidos, conceder red local si corresponde, iniciar sesión y recorrer creación/edición, consultas, seguimiento, resultados y API externa. Comprobar que los datos comerciales siguen existiendo después de reiniciar y volver a consultar el servidor. La cámara y el calendario requieren aplicaciones que atiendan sus acciones; abrir el editor del calendario no confirma el guardado del evento.

## Problemas frecuentes

| Situación | Comprobación |
| --- | --- |
| No conecta o no inicia sesión | Confirmar MySQL y backend en ejecución, puerto 8080, credenciales de demostración y permiso de red local cuando corresponda. |
| Funciona en emulador, pero no en teléfono | `10.0.2.2` es propio del emulador. Un teléfono requiere una configuración de conexión y red distinta. |
| `adb` no se reconoce | Utilizar la ruta completa de Platform Tools mostrada en las instrucciones anteriores. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | El APK instalado y el nuevo tienen firmas diferentes. Usar un emulador separado o desinstalar la versión previa, considerando que se perderán las fotos y otros datos locales. Los datos de MySQL permanecen en el servidor. |
| No aparecen regiones o comunas | Revisar internet, reintentar la API externa o utilizar la entrada manual disponible en el formulario. |
| Gradle no puede eliminar archivos en `app/build` | Revisar procesos que mantengan abiertos los archivos y los permisos del proyecto. El mensaje por sí solo no identifica a OneDrive como causa. |
| Las pruebas pasan pero falla la exportación | Utilizar el `medir-cobertura.ps1` actualizado, que contempla rutas largas en PowerShell 5.1. |

## Recorrido de demostración

1. Encender MySQL y Spring Boot y abrir la app en el emulador.
2. Iniciar sesión, mostrar el resumen y buscar una oportunidad.
3. Crear o editar datos de demostración y volver a consultar para comprobar la persistencia remota.
4. Registrar una gestión; programar una próxima acción solo si corresponde.
5. Mostrar la asignación de responsables desde la cuenta de supervisor.
6. Mostrar los selectores de región y comuna, capturar una fotografía y abrir el calendario nativo.
7. Mostrar los resultados de JUnit y JaCoCo; para repetirlos, ejecutar `medir-cobertura.ps1`.
8. Mostrar y probar el APK firmado definitivo y sus evidencias de firma.

## Evidencias de entrega

- Fuentes Android y sus pruebas en este repositorio; fuentes Spring Boot en el repositorio del backend enlazado al inicio.
- APK release en `app/release/`, capturas y comprobación de firma en `docs/evidencias/`.
- Informe de cobertura regenerable con `medir-cobertura.ps1` y documentación de su alcance.
- Keystore de demostración en `apk firmado y llave/agencia-atenas-release`; contraseñas de firma no incluidas en la documentación.

Las capturas y verificaciones corresponden al archivo y fechas indicados. Este README no afirma que se haya publicado el proyecto, comprobado el historial remoto de los integrantes ni realizado una prueba funcional del APK release por el hecho de generarlo.



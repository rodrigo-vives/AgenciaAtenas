# Agencia Atenas

Aplicación Android académica para gestionar oportunidades y activaciones comerciales: organizaciones, contactos, eventos, responsables, seguimientos y resultados. La app consulta y guarda los datos mediante Retrofit y un backend Spring Boot conectado a MySQL. Se utilizan datos ficticios para la demostración.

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
- Registro y consulta de organizaciones y contactos; consulta de sus historiales relacionados.
- Registro de gestiones, próxima acción opcional y resolución de tareas enlazada con su historial.
- Resultados de activación con fecha, evaluación, observaciones e indicadores opcionales.
- Perfil con información de la cuenta y número de oportunidades visibles.
- Regiones y comunas obtenidas de una API externa, con reintento y entrada manual alternativa.
- Fotografías mediante la cámara externa, almacenamiento privado, vista previa y ampliación.
- Apertura del calendario nativo con datos del evento para que el usuario confirme su guardado.

Los formularios validan datos obligatorios, formatos, longitudes, cantidades y fechas. El supervisor tiene acceso a la cartera completa; el ejecutivo solo a las oportunidades autorizadas por el backend. El cierre o descarte de una oportunidad se representa mediante su estado; la interfaz no ofrece borrado físico de registros.

## Arquitectura y tecnologías

```text
Pantallas Compose → ViewModel / StateFlow → Repository → Retrofit
                                                          ↓
                                              API Spring Boot → MySQL
```

La API propia se implementa en un backend monolítico con controladores y servicios separados por dominio. Los datos se relacionan mediante IDs en cinco tablas: `usuarios`, `organizaciones`, `contactos`, `oportunidades` y `seguimientos`; esta última también contiene resultados e indicadores de activación.

Android utiliza Kotlin, Jetpack Compose, Material 3, Navigation, ViewModel, StateFlow, coroutines y Retrofit 3.0.0. Configuración actual: `applicationId = com.agencia.atenas`, `minSdk = 24`, `compileSdk/targetSdk = 37`, `versionCode = 1` y `versionName = 1.0`. El backend utiliza Spring Boot, Java 17 y MySQL.

`DatosRemotos` comparte una copia en memoria: se actualiza después de guardar, al volver a la app y periódicamente cada 15 segundos con la sesión abierta. No utiliza WebSockets. La autenticación HTTP Basic se conserva solo en memoria y no se envía al servicio externo. El backend comprueba los permisos en cada solicitud.

La base Room versión 5 y los repositorios `*LocalRepository` se conservan como implementación histórica, pero ya no son la fuente de datos de la app. Las fotos actuales se guardan en `filesDir/evidencias_backend/ID/`; las anteriores permanecen en `filesDir/evidencias/ID/`. No se suben fotos a MySQL ni se mezclan ambas carpetas.

| Carpeta de producción | Contenido |
| --- | --- |
| `app/src/main/java/com/agencia/atenas/ui/` | Pantallas, ViewModels y estados: login, inicio, catálogos, perfil, evidencias, ubicaciones y oportunidades. Colores en `ui/theme/Color.kt`. |
| `app/src/main/java/com/agencia/atenas/data/` | API, adaptadores, repositorios, modelos y Room histórico. |
| `app/src/main/java/com/agencia/atenas/utils/` | Sesión, validaciones, fechas e imágenes. |
| `app/src/test/java/com/agencia/atenas/` | Pruebas JVM organizadas en paquetes equivalentes a producción y apoyo compartido. |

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

| Resultado verificado el 21/11/2026 | Medición |
| --- | --- |
| Pruebas aprobadas | **93**, sin fallos, errores ni omitidas |
| Cobertura de líneas | **94,06 %**: 1553 de 1651 |
| Cobertura de ramas | **82,23 %**: 768 de 934 |
| Umbral automático | **80 % en líneas y ramas**, comprobados por separado |

Se miden ViewModels, repositorios activos, sesión, adaptadores, validaciones, filtros, fechas, ubicaciones y utilidades. Se excluyen presentación Compose, código generado y Room histórico; el alcance está explicado en [COBERTURA_PRUEBAS.md](COBERTURA_PRUEBAS.md). No se afirma cobertura de la interfaz completa ni del servidor SQL.

### Ejemplo de pruebas ya ejecutado

En la raíz, junto a `app`, está **[evidencias-pruebas/](evidencias-pruebas/README.md)**. Contiene un ejemplo completo de la ejecución del **21/11/2026 a las 22:24**, disponible para revisar sin ejecutar primero el proyecto:

- [Informe de cobertura JaCoCo](evidencias-pruebas/ejemplo-2026-11-21/jacoco/html/index.html).
- [Resultados de pruebas JUnit](evidencias-pruebas/ejemplo-2026-11-21/junit/index.html).
- [Resumen verificable](evidencias-pruebas/ejemplo-2026-11-21/resumen.json) y [registro de Gradle](evidencias-pruebas/ejemplo-2026-11-21/ejecucion.log).
- [ZIP con toda la evidencia](evidencias-pruebas/ejemplo-2026-11-21/evidencia-cobertura.zip).

Esta carpeta no está excluida por el `.gitignore` actual: debe incluirse en el commit y push del equipo. Para visualizar los HTML, descargar el repositorio o extraer el ZIP completo y abrir `index.html` en el navegador; GitHub puede mostrar el código HTML en vez del informe renderizado. El ejemplo conserva su fecha y resultados; no sustituye volver a medir si cambia la lógica.

### Volver a ejecutar las pruebas y JaCoCo

Ejecutar desde PowerShell, junto a `gradlew.bat`:

```powershell
.\medir-cobertura.ps1
```

El script vuelve a lanzar JUnit y JaCoCo con `:app:verificarCobertura` directamente en este proyecto y exporta los informes a **`evidencias-pruebas/ejecuciones/FECHA-HORA/`**. Gradle puede reutilizar tareas si sus entradas no cambiaron. Los informes originales se generan en `app/build/reports/`. No crea otra copia del proyecto ni borra carpetas. No necesita emulador, backend ni MySQL; la primera ejecución puede descargar dependencias.

- `jacoco/html/index.html`: cobertura por paquete, clase y línea.
- `junit/index.html`: casos y resultados de las pruebas.
- `resumen.json`, XML y `ejecucion.log`: contadores y registro de ejecución.
- `evidencia-cobertura.zip`: paquete completo para consultar o entregar.

La evidencia actual se publica desde `evidencias-pruebas/`, no desde `output/entrega/`. El ejemplo ya generado se conserva y cada ejecución del script crea otra carpeta con su propia fecha. Volver a medir después de modificar la lógica. La [guía de estudio en PDF](output/pdf/Guia_pruebas_y_cobertura_Agencia_Atenas.pdf) explica cómo ejecutar, interpretar y demostrar las pruebas en clase; para la ubicación de exportación vigente, utilizar este README y `COBERTURA_PRUEBAS.md`.

Las pruebas de dispositivo están en `app/src/androidTest/`. Las integraciones reales son opcionales: `BackendCompletoTest` requiere `backend=true`, servidor y datos de prueba; `UbicacionesExternasTest` requiere `ubicaciones=true` e internet. Las pruebas unitarias anteriores simulan dependencias y no sustituyen la prueba funcional del APK firmado.

## APK release y firma

- **APK generado:** [app/release/app-release.apk](app/release/app-release.apk), 4 410 332 bytes, versión `1.0` / código `1`.
- **Aplicación:** `com.agencia.atenas`.
- **Firma verificada el 21/11/2026:** `apksigner verify --verbose --print-certs` terminó con código **0**, resultado **Verifies**, un firmante y esquema **v2 válido**.
- **Evidencia técnica:** [salida de verificación de firma](docs/evidencias/verificacion-firma.txt).
- **SHA-256 del APK verificado:** `1683dbc63b6ee9597d0c42d661282cf85057fd9a8ff53624187d75ba0084934a`.

La firma se generó con el asistente de Android Studio: **Build → Generate Signed Bundle / APK → APK**, seleccionando la llave existente y la variante **release**. La configuración de compilación y versión está en [app/build.gradle.kts](app/build.gradle.kts). Actualmente la selección del keystore se hace en el asistente; no hay una configuración `signingConfigs` automatizada en Gradle. Ejecutar `assembleRelease` por sí solo no sustituye esa selección cuando la firma no está configurada.

Para repetir la generación, abrir ese asistente, elegir el mismo archivo de keystore, alias y contraseñas, seleccionar `release` y conservar el APK de salida. Para una actualización, mantener `applicationId` y clave de firma y aumentar `versionCode`. La llave privada y las contraseñas se conservan fuera del repositorio público y se entregan al docente por un medio privado.

### Capturas del APK y de la llave

**APK release generado en Android Studio:**

![Archivo app-release.apk generado](docs/evidencias/apk-generado.png)

**Archivo de keystore creado para la firma:**

![Archivo de la llave de firma conservado fuera del proyecto](docs/evidencias/llave-generada.png)

La segunda captura muestra el archivo `agencia-atenas-release` sin extensión visible. Es evidencia del almacén utilizado; no se publica su contenido ni se añade el archivo privado al proyecto. La captura por sí sola no acredita la firma: esa comprobación está en el registro de `apksigner` enlazado arriba.

### Verificar e instalar el APK

Con Android SDK Build Tools y Platform Tools disponibles en la terminal, desde la raíz del proyecto:

```powershell
apksigner verify --verbose --print-certs .\app\release\app-release.apk
adb install -r .\app\release\app-release.apk
```

Si esos comandos no están en `PATH`, utilizar las rutas completas a `apksigner.bat` y `adb.exe` del SDK. Un APK `debug` firmado con otra clave no puede actualizarse directamente con esta firma `release`: utilizar un emulador de pruebas separado o una instalación compatible para conservar los datos existentes.

La **firma del archivo está verificada**. La **instalación y prueba funcional de este APK release quedan por confirmar**: mantener el backend y MySQL encendidos, conceder red local si corresponde, iniciar sesión y recorrer creación/edición, consultas, seguimiento, resultados y API externa. La cámara y Calendar requieren aplicaciones que atiendan sus acciones; abrir el editor del calendario no confirma el guardado del evento.

## Evidencias de entrega

- Fuentes Android y sus pruebas en este repositorio; fuentes Spring Boot en el repositorio del backend enlazado al inicio.
- APK release en `app/release/`, capturas y comprobación de firma en `docs/evidencias/`.
- Informe de cobertura regenerable con `medir-cobertura.ps1` y documentación de su alcance.
- Keystore y credenciales de firma conservados y entregados por separado, fuera del GitHub público.

Las capturas y verificaciones corresponden al archivo y fechas indicados. Este README no afirma que se haya publicado el proyecto, comprobado el historial remoto de los integrantes ni realizado una prueba funcional del APK release por el hecho de generarlo.

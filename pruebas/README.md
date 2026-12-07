# Evidencias de pruebas y cobertura

Esta carpeta está en la raíz del proyecto y no está excluida por el `.gitignore` actual. Se preparó para incluirla en el repositorio junto con el código de las pruebas.

## Ejemplo ya ejecutado

La carpeta [actual](actual/) conserva una ejecución completa del **06/12/2026 a las 20:48**, con **115 pruebas aprobadas**, **94,16 % de líneas** y **82,27 % de ramas**. Es un resultado ya generado, no una simulación del informe ni una afirmación basada solo en el README.

- [Abrir informe JaCoCo](actual/jacoco/html/index.html): cobertura por paquete, clase y línea.
- [Abrir resultados JUnit](actual/junit/index.html): pruebas ejecutadas y sus resultados.
- [Resumen de la ejecución](actual/resumen.json).
- [Registro de Gradle](actual/ejecucion.log).
- [Descargar ZIP completo](actual/evidencia-cobertura.zip).

Para ver el HTML con estilos y enlaces, descargar el repositorio o extraer el ZIP completo y abrir el `index.html` correspondiente en un navegador. GitHub puede mostrar el código del HTML en vez de renderizar el informe como página web.

## Generar una medición nueva

Desde PowerShell en la raíz, junto a `gradlew.bat`:

```powershell
.\medir-cobertura.ps1
```

El script vuelve a ejecutar el proceso de JUnit y JaCoCo mediante `:app:verificarCobertura`, comprueba el 80 % mínimo tanto en líneas como en ramas y exporta una nueva carpeta en `pruebas/FECHA-HORA/`. Gradle puede reutilizar tareas sin cambios. Esta es la evidencia vigente. Las nuevas mediciones reflejan el código ejecutado en cada momento; las ejecuciones antiguas o incompletas se retiraron.

Las pruebas fuente están en `app/src/test/` y la configuración de JaCoCo está en `app/build.gradle.kts`. Los informes originales de Gradle se generan en `app/build/reports/`; esta carpeta reúne la evidencia exportada para la entrega. No se duplica el proyecto para ejecutar pruebas.



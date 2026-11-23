param([string]$Jdk = $env:JAVA_HOME)

# Ejecuta las pruebas directamente en este proyecto y exporta sus informes.
$ErrorActionPreference = 'Stop'
$proyecto = $PSScriptRoot
if (-not (Test-Path -LiteralPath (Join-Path $proyecto 'gradlew.bat'))) {
    throw 'Este archivo debe estar junto a gradlew.bat.'
}
if ([string]::IsNullOrWhiteSpace($Jdk)) {
    $Jdk = Join-Path $env:ProgramFiles 'Android/Android Studio/jbr'
}
if (-not (Test-Path -LiteralPath (Join-Path $Jdk 'bin/java.exe'))) {
    throw 'Indica el JDK de Android Studio con -Jdk o configura JAVA_HOME.'
}
$marca = Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$destino = Join-Path $proyecto ('evidencias-pruebas/ejecuciones/' + $marca)
New-Item -ItemType Directory -Path $destino | Out-Null

$javaAnterior = $env:JAVA_HOME
try {
    $env:JAVA_HOME = $Jdk
    Push-Location -LiteralPath $proyecto
    try {
        # PowerShell 5.1 convierte stderr nativo en NativeCommandError incluso
        # cuando Java solo emite una advertencia. Conservar la salida y decidir
        # el éxito por el código real de Gradle, no por el canal de salida.
        $preferenciaAnterior = $ErrorActionPreference
        try {
            $ErrorActionPreference = 'Continue'
            & (Join-Path $proyecto 'gradlew.bat') ':app:verificarCobertura' '--console=plain' 2>&1 |
                ForEach-Object { $_.ToString() } |
                Tee-Object -FilePath (Join-Path $destino 'ejecucion.log')
            $codigo = $LASTEXITCODE
        } finally { $ErrorActionPreference = $preferenciaAnterior }
    } finally { Pop-Location }
    if ($codigo -ne 0) { throw "Las pruebas o el mínimo del 80 % fallaron. Revisa $destino/ejecucion.log" }

    $reporte = Join-Path $proyecto 'app/build/reports/jacoco/informeCobertura'
    $xml = Join-Path $reporte 'informeCobertura.xml'
    if (-not (Test-Path -LiteralPath $xml)) { throw 'JaCoCo no generó el informe; no se puede acreditar cobertura.' }
    [xml]$medicion = Get-Content -LiteralPath $xml -Raw -Encoding UTF8
    $lineas = $medicion.report.counter | Where-Object type -EQ 'LINE'
    $cubiertas = [int]$lineas.covered
    $total = $cubiertas + [int]$lineas.missed
    if ($total -le 0) { throw 'El informe no contiene líneas de lógica.' }
    $porcentaje = 100.0 * $cubiertas / $total
    if ($porcentaje -lt 80) { throw "Cobertura insuficiente: $porcentaje %" }
    $ramas = $medicion.report.counter | Where-Object type -EQ 'BRANCH'
    $ramasCubiertas = [int]$ramas.covered
    $ramasTotales = $ramasCubiertas + [int]$ramas.missed
    if ($ramasTotales -le 0) { throw 'El informe no contiene ramas de lógica.' }
    $porcentajeRamas = 100.0 * $ramasCubiertas / $ramasTotales
    if ($porcentajeRamas -lt 80) { throw "Cobertura de ramas insuficiente: $porcentajeRamas %" }

    Copy-Item -LiteralPath $reporte -Destination (Join-Path $destino 'jacoco') -Recurse
    Copy-Item -LiteralPath (Join-Path $proyecto 'app/build/reports/tests/testDebugUnitTest') -Destination (Join-Path $destino 'junit') -Recurse
    Copy-Item -LiteralPath (Join-Path $proyecto 'app/build/test-results/testDebugUnitTest') -Destination (Join-Path $destino 'resultados-junit') -Recurse
    $pruebas = 0
    Get-ChildItem -LiteralPath (Join-Path $destino 'resultados-junit') -Filter 'TEST-*.xml' | ForEach-Object {
        [xml]$resultado = Get-Content -LiteralPath $_.FullName -Raw -Encoding UTF8
        $pruebas += [int]$resultado.testsuite.tests
    }
    [ordered]@{ fecha = (Get-Date -Format o); pruebas = $pruebas; lineasCubiertas = $cubiertas;
        lineasTotales = $total; coberturaLineas = [math]::Round($porcentaje, 2);
        ramasCubiertas = $ramasCubiertas; ramasTotales = $ramasTotales;
        coberturaRamas = [math]::Round($porcentajeRamas, 2); minimo = 80;
        proyecto = $proyecto } | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $destino 'resumen.json') -Encoding UTF8
    Compress-Archive -LiteralPath (Join-Path $destino 'jacoco'), (Join-Path $destino 'junit'), (Join-Path $destino 'resultados-junit'), (Join-Path $destino 'resumen.json'), (Join-Path $destino 'ejecucion.log') -DestinationPath (Join-Path $destino 'evidencia-cobertura.zip')
    Write-Host ("Resultado: {0} pruebas; {1:N2} % de líneas cubiertas ({2}/{3})." -f $pruebas, $porcentaje, $cubiertas, $total)
    Write-Host ("Ramas: {0:N2} % ({1}/{2}). Mínimo del 80 % comprobado para líneas y ramas." -f $porcentajeRamas, $ramasCubiertas, $ramasTotales)
    Write-Host "Abre: $destino/jacoco/html/index.html"
    Write-Host "Entrega: $destino/evidencia-cobertura.zip"
} finally { $env:JAVA_HOME = $javaAnterior }

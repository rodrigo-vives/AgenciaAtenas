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
$empaquetador = Join-Path $Jdk 'bin/jar.exe'
if (-not (Test-Path -LiteralPath $empaquetador)) {
    throw 'El JDK debe incluir bin/jar.exe para empaquetar las evidencias.'
}

function Copiar-Informe([string]$Origen, [string]$DestinoInforme) {
    if (-not (Test-Path -LiteralPath $Origen -PathType Container)) {
        throw "No existe el informe: $Origen"
    }
    # Robocopy admite rutas largas en Windows PowerShell 5.1. No usa /MIR ni borra archivos.
    & robocopy.exe $Origen $DestinoInforme /E /R:1 /W:1 /NFL /NDL /NJH /NJS /NP | Out-Null
    if ($LASTEXITCODE -ge 8) { throw "No se pudo copiar el informe: $Origen (código $LASTEXITCODE)" }
}
$marca = Get-Date -Format 'yyMMdd-HHmmss'
$destino = Join-Path $proyecto ('pruebas/' + $marca)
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

    Copiar-Informe $reporte (Join-Path $destino 'jacoco')
    Copiar-Informe (Join-Path $proyecto 'app/build/reports/tests/testDebugUnitTest') (Join-Path $destino 'junit')
    Copiar-Informe (Join-Path $proyecto 'app/build/test-results/testDebugUnitTest') (Join-Path $destino 'resultados-junit')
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
    # jar crea un ZIP estándar y evita también el límite de rutas de Compress-Archive en PS 5.1.
    Push-Location -LiteralPath $destino
    try {
        & $empaquetador --create --file evidencia-cobertura.zip --no-manifest jacoco junit resultados-junit resumen.json ejecucion.log
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo crear el ZIP de evidencias.' }
    } finally { Pop-Location }
    Write-Host ("Resultado: {0} pruebas; {1:N2} % de líneas cubiertas ({2}/{3})." -f $pruebas, $porcentaje, $cubiertas, $total)
    Write-Host ("Ramas: {0:N2} % ({1}/{2}). Mínimo del 80 % comprobado para líneas y ramas." -f $porcentajeRamas, $ramasCubiertas, $ramasTotales)
    Write-Host "Abre: $destino/jacoco/html/index.html"
    Write-Host "Entrega: $destino/evidencia-cobertura.zip"
} finally { $env:JAVA_HOME = $javaAnterior }


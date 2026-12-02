param(
    [string]$XamppRoot
)

$ErrorActionPreference = 'Stop'
$backend = Join-Path $PSScriptRoot 'backend'
$java21 = Join-Path $env:ProgramFiles 'Android/Android Studio/jbr'
if (!(Test-Path "$java21/bin/java.exe")) {
    $java21 = $env:JAVA_HOME
}
if (!$java21 -or !(Test-Path "$java21/bin/java.exe")) {
    throw 'Configura JAVA_HOME con un JDK 21.'
}

$candidatos = @($XamppRoot, 'C:/xampp', (Join-Path $env:USERPROFILE 'Downloads/Cxampp_nuevo'))
$xampp = $candidatos | Where-Object { $_ -and (Test-Path "$_/mysql/bin/mysqld.exe") } |
    Select-Object -First 1
if (!$xampp) {
    throw 'Indica la carpeta de XAMPP con -XamppRoot, o sigue el arranque manual en README.md.'
}

$bin = Join-Path $xampp 'mysql/bin'
$datos = Join-Path $backend 'datos/demo'
$jar = Join-Path $backend 'target/induztek-backend-1.0.0.jar'
$env:JAVA_HOME = $java21
$puertoDb = 13318
$puertoOficina = 8083
$db = $null

Push-Location $backend
try {
    if (!(Test-Path -LiteralPath $jar)) {
        & .\mvnw.cmd -DskipTests package
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo empaquetar Oficina.' }
    }

    if (!(Test-Path "$datos/mysql")) {
        New-Item -ItemType Directory -Force -Path (Split-Path $datos) | Out-Null
        & "$bin/mysql_install_db.exe" "--datadir=$datos" --silent
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo inicializar la base local.' }
    }

    # Esta instancia escucha solo en el equipo local y usa datos propios de la demo.
    $db = Start-Process "$bin/mysqld.exe" -PassThru -WindowStyle Hidden `
        -ArgumentList ('--no-defaults --datadir="' + $datos + '" --bind-address=127.0.0.1 --port=' + $puertoDb + ' --console') `
        -RedirectStandardOutput 'target/demo-db.log' -RedirectStandardError 'target/demo-db-error.log'

    $lista = $false
    for ($i = 0; $i -lt 20; $i++) {
        if ($db.HasExited) { throw 'MariaDB se cerrÃ³. Revisa backend/target/demo-db-error.log.' }
        & "$bin/mysqladmin.exe" --protocol=tcp -h 127.0.0.1 -P $puertoDb -u root ping 2>$null | Out-Null
        if ($LASTEXITCODE -eq 0) { $lista = $true; break }
        Start-Sleep -Milliseconds 500
    }
    if (!$lista) { throw 'MariaDB no respondiÃ³ en el puerto de demostraciÃ³n.' }

    & "$bin/mysql.exe" --protocol=tcp -h 127.0.0.1 -P $puertoDb -u root `
        -e 'CREATE DATABASE IF NOT EXISTS induztek_protocolos'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo abrir el esquema de Oficina.' }

    $env:DB_URL = "jdbc:mysql://127.0.0.1:$puertoDb/induztek_protocolos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    $env:DB_USER = 'root'
    Write-Host "Arrancando Oficina en http://127.0.0.1:$puertoOficina. Deja abierta esta terminal."
    & "$java21/bin/java.exe" -jar $jar "--server.port=$puertoOficina" --server.address=127.0.0.1 --spring.datasource.password=
    if ($LASTEXITCODE -ne 0) { throw 'Spring Boot se detuvo con un error.' }
} finally {
    if ($db -and !$db.HasExited) {
        & "$bin/mysqladmin.exe" --protocol=tcp -h 127.0.0.1 -P $puertoDb -u root shutdown 2>$null | Out-Null
        if ($LASTEXITCODE -ne 0 -and !$db.HasExited) { Stop-Process -Id $db.Id }
    }
    Pop-Location
}

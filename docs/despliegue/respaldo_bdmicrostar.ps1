# RNF-04: respaldo diario de la base de datos bdmicrostar.
# Uso: powershell -File respaldo_bdmicrostar.ps1 [-Destino C:\respaldos\microstar]
# La contrasena se toma de la variable DB_PASSWORD; si no existe, pg_dump la pide.
param(
    [string]$Destino = "$env:USERPROFILE\respaldos\microstar",
    [string]$Base = "bdmicrostar",
    [string]$PgBin = "C:\Program Files\PostgreSQL\18\bin",
    [int]$DiasConservados = 7
)

New-Item -ItemType Directory -Force $Destino | Out-Null
if ($env:DB_PASSWORD) { $env:PGPASSWORD = $env:DB_PASSWORD }
$usuario = if ($env:DB_USER) { $env:DB_USER } else { "postgres" }

$archivo = Join-Path $Destino ("{0}_{1}.backup" -f $Base, (Get-Date -Format "yyyyMMdd_HHmm"))
& "$PgBin\pg_dump.exe" -U $usuario -h localhost -F c -f $archivo $Base
if ($LASTEXITCODE -ne 0) { Write-Error "El respaldo fallo."; exit 1 }

# Conserva solo los respaldos de los ultimos dias
Get-ChildItem $Destino -Filter "${Base}_*.backup" |
    Where-Object { $_.LastWriteTime -lt (Get-Date).AddDays(-$DiasConservados) } |
    Remove-Item -Confirm:$false

Write-Output "Respaldo creado: $archivo"

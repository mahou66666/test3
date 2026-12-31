param([switch]$MySQL)
$ErrorActionPreference = 'Stop'
Push-Location -LiteralPath (Join-Path $PSScriptRoot 'backend')
$names = @('SPRING_PROFILES_ACTIVE','DB_USER','DB_PASSWORD','LAB_ADMIN_PASSWORD','LAB_USER_PASSWORD','LAB_JWT_KEY')
$prior = @{}
foreach ($name in $names) { $prior[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }
function Read-LabPassword([string]$prompt) {
    return [System.Net.NetworkCredential]::new('', (Read-Host $prompt -AsSecureString)).Password
}
try {
    if ($MySQL) {
        $env:SPRING_PROFILES_ACTIVE = 'mysql'
        if (-not $env:DB_USER) { $env:DB_USER = Read-Host 'MySQL username' }
        if (-not $env:DB_PASSWORD) { $env:DB_PASSWORD = Read-LabPassword 'MySQL password' }
    } else {
        $env:SPRING_PROFILES_ACTIVE = 'demo'
    }
    if (-not $env:LAB_ADMIN_PASSWORD) { $env:LAB_ADMIN_PASSWORD = Read-LabPassword 'Initial admin password (8+ characters)' }
    if (-not $env:LAB_USER_PASSWORD) { $env:LAB_USER_PASSWORD = Read-LabPassword 'Initial student password (8+ characters)' }
    if (-not $env:LAB_JWT_KEY) {
        $bytes = New-Object byte[] 32
        $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
        $env:LAB_JWT_KEY = [Convert]::ToBase64String($bytes)
    }
    $jar = 'target/study-lab4-1.0.jar'
    if (-not (Test-Path -LiteralPath $jar)) {
        & mvn.cmd -s lab-settings.xml -gs lab-settings.xml package
        if ($LASTEXITCODE -ne 0) { throw 'Maven build failed' }
    }
    & java -jar $jar
    if ($LASTEXITCODE -ne 0) { throw 'Backend stopped with an error' }
} finally {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name, $prior[$name], 'Process') }
    Pop-Location
}

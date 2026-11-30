[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$backendRoot = Split-Path -Parent $PSScriptRoot
$variableNames = @(
    'DB_URL', 'DB_USERNAME', 'DB_PASSWORD', 'SPRING_PROFILES_ACTIVE',
    'SPRING_FLYWAY_ENABLED', 'SPRING_JPA_HIBERNATE_DDL_AUTO',
    'SPRING_MAIN_WEB_APPLICATION_TYPE', 'AGENDIX_SEED_ENABLED',
    'SEED_ADMIN_PASSWORD', 'SEED_EMPLOYEE_PASSWORD'
)
$previousValues = @{}
$plainValues = @()

function ConvertFrom-SecureStringToPlainText([Security.SecureString]$SecureValue) {
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($SecureValue)
    try {
        return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    }
    finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    }
}

function Test-StrongSeedPassword([string]$Password) {
    if ([string]::IsNullOrWhiteSpace($Password)) { return $false }
    $byteLength = [Text.Encoding]::UTF8.GetByteCount($Password)
    return $Password.Length -ge 12 -and $byteLength -le 72 `
        -and $Password -match '[a-z]' `
        -and $Password -match '[A-Z]' `
        -and $Password -match '\d' `
        -and $Password -match '[^A-Za-z\d\s]' `
        -and $Password -notmatch '\s'
}

try {
    foreach ($name in $variableNames) {
        $previousValues[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    }

    $dbPasswordSecure = Read-Host 'Contrasena de MySQL para agendix_dev' -AsSecureString
    $adminPasswordSecure = Read-Host 'Contrasena para admin@agendix.local' -AsSecureString
    $employeePasswordSecure = Read-Host 'Contrasena para empleado@agendix.local' -AsSecureString

    $dbPassword = ConvertFrom-SecureStringToPlainText $dbPasswordSecure
    $adminPassword = ConvertFrom-SecureStringToPlainText $adminPasswordSecure
    $employeePassword = ConvertFrom-SecureStringToPlainText $employeePasswordSecure
    $plainValues += $dbPassword, $adminPassword, $employeePassword

    if (-not (Test-StrongSeedPassword $adminPassword) -or -not (Test-StrongSeedPassword $employeePassword)) {
        throw 'Las contrasenas de las cuentas de demostracion deben tener entre 12 y 72 bytes, mayuscula, minuscula, numero y simbolo, sin espacios.'
    }
    if ($adminPassword -ceq $employeePassword) {
        throw 'Las contrasenas de las cuentas de demostracion deben ser diferentes.'
    }

    $env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/agendix_db?serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true'
    $env:DB_USERNAME = 'agendix_dev'
    $env:DB_PASSWORD = $dbPassword
    $env:SPRING_PROFILES_ACTIVE = 'dev-seed'
    $env:SPRING_FLYWAY_ENABLED = 'false'
    $env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
    $env:SPRING_MAIN_WEB_APPLICATION_TYPE = 'none'
    $env:AGENDIX_SEED_ENABLED = 'true'
    $env:SEED_ADMIN_PASSWORD = $adminPassword
    $env:SEED_EMPLOYEE_PASSWORD = $employeePassword

    Push-Location $backendRoot
    try {
        & .\mvnw.cmd spring-boot:run '-Dspring-boot.run.main-class=com.agendix.seed.DevSeedApplication'
        if ($LASTEXITCODE -ne 0) {
            throw "El aprovisionamiento finalizo con codigo $LASTEXITCODE. No se realizaron reparaciones automaticas."
        }
    }
    finally {
        Pop-Location
    }
}
finally {
    foreach ($name in $variableNames) {
        $oldValue = $previousValues[$name]
        if ($null -eq $oldValue) {
            Remove-Item "Env:$name" -ErrorAction SilentlyContinue
        }
        else {
            Set-Item "Env:$name" $oldValue
        }
    }
    $dbPassword = $null
    $adminPassword = $null
    $employeePassword = $null
    $plainValues = $null
    $dbPasswordSecure = $null
    $adminPasswordSecure = $null
    $employeePasswordSecure = $null
}

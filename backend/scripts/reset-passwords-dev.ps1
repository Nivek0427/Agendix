[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$variableNames = @(
    'JAVA_HOME', 'DB_URL', 'DB_USERNAME', 'DB_PASSWORD', 'JWT_SECRET', 'SPRING_PROFILES_ACTIVE',
    'SPRING_FLYWAY_ENABLED', 'SPRING_JPA_HIBERNATE_DDL_AUTO',
    'SPRING_MAIN_WEB_APPLICATION_TYPE', 'AGENDIX_PASSWORD_RESET_ENABLED',
    'RESET_ADMIN_PASSWORD', 'RESET_EMPLOYEE_PASSWORD',
    'FLYWAY_URL', 'FLYWAY_USERNAME', 'FLYWAY_PASSWORD'
)
$previousValues = @{}
$dbPasswordSecure = $null
$adminPasswordSecure = $null
$employeePasswordSecure = $null
$passwordPointer = [IntPtr]::Zero
$adminPointer = [IntPtr]::Zero
$employeePointer = [IntPtr]::Zero
$jwtSecretBytes = $null
$temporaryJwtSecret = $null
$javaHome = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'

function Test-StrongResetPassword([string]$Password) {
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
    if (-not (Test-Path -LiteralPath $javaHome)) {
        throw "No se encontro el JDK 21 esperado en $javaHome"
    }

    foreach ($name in $variableNames) {
        $previousValues[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    }

    $env:JAVA_HOME = $javaHome
    $env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/agendix_db?serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true'
    $env:DB_USERNAME = 'agendix_dev'
    $env:SPRING_PROFILES_ACTIVE = 'dev,dev-password-reset'
    $env:SPRING_FLYWAY_ENABLED = 'false'
    $env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
    $env:SPRING_MAIN_WEB_APPLICATION_TYPE = 'none'
    $env:AGENDIX_PASSWORD_RESET_ENABLED = 'true'
    Remove-Item Env:FLYWAY_URL, Env:FLYWAY_USERNAME, Env:FLYWAY_PASSWORD -ErrorAction SilentlyContinue

    $dbPasswordSecure = Read-Host 'Contrasena de MySQL para agendix_dev' -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($dbPasswordSecure)
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $adminPasswordSecure = Read-Host 'Nueva contrasena para admin@agendix.local' -AsSecureString
    $employeePasswordSecure = Read-Host 'Nueva contrasena para empleado@agendix.local' -AsSecureString

    $adminPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($adminPasswordSecure)
    $adminPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($adminPointer)
    $employeePointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($employeePasswordSecure)
    $employeePassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($employeePointer)

    if (-not (Test-StrongResetPassword $adminPassword) -or -not (Test-StrongResetPassword $employeePassword)) {
        throw 'Las contrasenas deben tener entre 12 y 72 bytes, mayuscula, minuscula, numero y simbolo, sin espacios.'
    }
    if ($adminPassword -ceq $employeePassword) {
        throw 'Las contrasenas deben ser diferentes.'
    }

    $jwtSecretBytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $rng.GetBytes($jwtSecretBytes)
        $temporaryJwtSecret = [Convert]::ToBase64String($jwtSecretBytes)
    }
    finally {
        $rng.Dispose()
        [Array]::Clear($jwtSecretBytes, 0, $jwtSecretBytes.Length)
    }
    $env:JWT_SECRET = $temporaryJwtSecret
    $env:RESET_ADMIN_PASSWORD = $adminPassword
    $env:RESET_EMPLOYEE_PASSWORD = $employeePassword

    & (Join-Path $PSScriptRoot '..\mvnw.cmd') spring-boot:run '-Dspring-boot.run.main-class=com.agendix.AgendixApplication'
    if ($LASTEXITCODE -ne 0) {
        throw "El restablecimiento finalizo con codigo $LASTEXITCODE. No se realizaron reparaciones automaticas."
    }
}
finally {
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
    if ($adminPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($adminPointer)
    }
    if ($employeePointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($employeePointer)
    }
    if ($null -ne $dbPasswordSecure) {
        $dbPasswordSecure.Dispose()
    }
    if ($null -ne $adminPasswordSecure) {
        $adminPasswordSecure.Dispose()
    }
    if ($null -ne $employeePasswordSecure) {
        $employeePasswordSecure.Dispose()
    }
    foreach ($name in $variableNames) {
        $oldValue = $previousValues[$name]
        if ($null -eq $oldValue) {
            Remove-Item "Env:$name" -ErrorAction SilentlyContinue
        }
        else {
            Set-Item "Env:$name" $oldValue
        }
    }
    if ($null -ne $jwtSecretBytes) {
        [Array]::Clear($jwtSecretBytes, 0, $jwtSecretBytes.Length)
    }
    $adminPassword = $null
    $employeePassword = $null
    $dbPasswordSecure = $null
    $adminPasswordSecure = $null
    $employeePasswordSecure = $null
    $jwtSecretBytes = $null
    $temporaryJwtSecret = $null
}

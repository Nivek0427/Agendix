$ErrorActionPreference = 'Stop'

$javaHome = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
if (-not (Test-Path -LiteralPath $javaHome)) {
    throw "No se encontro el JDK 21 esperado en $javaHome"
}

$processVariables = @(
    'JAVA_HOME',
    'SPRING_PROFILES_ACTIVE',
    'DB_URL',
    'DB_USERNAME',
    'DB_PASSWORD',
    'JWT_SECRET',
    'FLYWAY_URL',
    'FLYWAY_USERNAME',
    'FLYWAY_PASSWORD',
    'SPRING_FLYWAY_ENABLED'
)
$previousValues = @{}
foreach ($variableName in $processVariables) {
    $previousValues[$variableName] = [Environment]::GetEnvironmentVariable($variableName, 'Process')
}

$securePassword = $null
$passwordPointer = [IntPtr]::Zero
$secureJwtSecret = $null
$jwtPointer = [IntPtr]::Zero

try {
    $env:JAVA_HOME = $javaHome
    $env:SPRING_PROFILES_ACTIVE = 'dev'
    Remove-Item Env:AGENDIX_SEED_ENABLED, Env:SEED_ADMIN_PASSWORD, Env:SEED_EMPLOYEE_PASSWORD -ErrorAction SilentlyContinue
    $env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/agendix_db?serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true'
    $env:DB_USERNAME = 'agendix_dev'
    $env:SPRING_FLYWAY_ENABLED = 'false'

    Remove-Item Env:FLYWAY_URL, Env:FLYWAY_USERNAME, Env:FLYWAY_PASSWORD -ErrorAction SilentlyContinue
    $securePassword = Read-Host 'Contrasena de agendix_dev' -AsSecureString
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $secureJwtSecret = Read-Host 'JWT_SECRET Base64 (minimo 256 bits)' -AsSecureString
    $jwtPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureJwtSecret)
    $env:JWT_SECRET = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($jwtPointer)

    & (Join-Path $PSScriptRoot '..\mvnw.cmd') spring-boot:run '-Dspring-boot.run.main-class=com.agendix.AgendixApplication'
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}
finally {
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
    if ($jwtPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($jwtPointer)
    }
    if ($null -ne $securePassword) {
        $securePassword.Dispose()
    }
    if ($null -ne $secureJwtSecret) {
        $secureJwtSecret.Dispose()
    }

    foreach ($variableName in $processVariables) {
        $previousValue = $previousValues[$variableName]
        if ($null -eq $previousValue) {
            Remove-Item "Env:$variableName" -ErrorAction SilentlyContinue
        } else {
            Set-Item "Env:$variableName" $previousValue
        }
    }
}

param([string]$Usuario = 'root', [string]$Servidor = '127.0.0.1', [int]$Porta = 3306)
$ErrorActionPreference = 'Stop'
$java = Get-Command java.exe -ErrorAction SilentlyContinue
$javaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
$executavel = if ($java) { $java.Source } elseif ($javaHome) { Join-Path $javaHome 'bin\java.exe' }
if (!$executavel -or !(Test-Path -LiteralPath $executavel)) { throw 'Instale o JDK 17 ou superior.' }
$jar = Join-Path $PSScriptRoot 'target\biblioteca-desktop-1.0.jar'
if (!(Test-Path -LiteralPath $jar)) { throw 'Execute mvn clean package para gerar o JAR.' }
$mysql = Get-Command mysql.exe -ErrorAction SilentlyContinue
$cliente = if ($mysql) { $mysql.Source } else { 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' }
$senha = Read-Host "Senha do MySQL para $Usuario" -AsSecureString
$senhaTexto = [Net.NetworkCredential]::new('', $senha).Password
if (Test-Path -LiteralPath $cliente) {
    $senhaAnterior = $env:MYSQL_PWD
    try {
        $env:MYSQL_PWD = $senhaTexto
        & $cliente "--host=$Servidor" "--port=$Porta" "--user=$Usuario" '--connect-timeout=4' '--database=biblioteca_db' '--execute=SELECT id FROM usuario LIMIT 0; SELECT id FROM livro LIMIT 0;'
        if ($LASTEXITCODE -ne 0) {
            throw 'Confira o erro do MySQL acima. Se o banco ou as tabelas estiverem faltando, execute biblioteca_db.sql no Workbench.'
        }
    } finally {
        $env:MYSQL_PWD = $senhaAnterior
    }
}
$env:BIBLIOTECA_DB_USUARIO = $Usuario
$env:BIBLIOTECA_DB_URL = "jdbc:mysql://$($Servidor):$Porta/biblioteca_db"
$anterior = $env:BIBLIOTECA_DB_SENHA
try {
    $env:BIBLIOTECA_DB_SENHA = $senhaTexto
    & $executavel -jar $jar
} finally {
    $env:BIBLIOTECA_DB_SENHA = $anterior
}

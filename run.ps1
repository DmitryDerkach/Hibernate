# 2026: one-command run of the Hibernate course (Windows PowerShell). Needs JDK 11+ and Docker.
#   .\run.ps1                  the same as .\run.ps1 course
#   .\run.ps1 course           every lesson in order (com.dmitry.runner.CourseRunner) with the SQL Hibernate writes
#   .\run.ps1 lesson14         one lesson; .\run.ps1 list shows them all
#   .\run.ps1 runner           the last main of the course (HibernateRunner, lessons 25-34)
#   .\run.ps1 test             JUnit tests on the database
#   .\run.ps1 reset            re-create the tables (empty)
#   .\run.ps1 stop             stop the database
# PostgreSQL 18 runs in Docker on port 5436 ($env:DB_PORT = "5440" uses another one). Every run starts from empty tables.
param(
    [string]$Command = "course"
)
# No $ErrorActionPreference = "Stop": Windows PowerShell 5.1 would treat docker's progress output on stderr
# as an error. Each step's exit code is checked instead.
$script:code = 0

function Invoke-Step([scriptblock]$Block) {
    if ($script:code -ne 0) { return }
    & $Block
    $script:code = $LASTEXITCODE
}

function Write-Title([string]$Text) {
    Write-Host ""
    Write-Host "== $Text ==" -ForegroundColor Cyan
}

$port = if ($env:DB_PORT) { $env:DB_PORT } else { "5436" }
$dbUrl = "jdbc:postgresql://localhost:$port/postgres"
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { "java" }
# JDK 17 on Windows would print the Cyrillic of the comments in the log as "?????" without these
$javaOpts = @("-Dstdout.encoding=UTF-8", "-Dsun.stdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Dsun.stderr.encoding=UTF-8")

function Start-Database {
    $env:DB_PORT = $port
    Invoke-Step { docker compose up -d --wait }
}

function Reset-Database {
    Start-Database
    if ($script:code -ne 0) { return }
    Get-Content hibernate\db\01_schema.sql -Raw | docker compose exec -T db psql -q -U postgres -d postgres
    $script:code = $LASTEXITCODE
}

# compile once and ask Maven for the class path of the dependencies; then plain java runs quickly
function Invoke-Class([string[]]$ClassAndArgs) {
    if ($script:code -ne 0) { return }
    Set-Location hibernate
    try {
        & .\mvnw.cmd -B -q compile dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt" "-Dmdep.includeScope=runtime"
        $script:code = $LASTEXITCODE
        if ($script:code -ne 0) { return }
        $cp = "target/classes;" + (Get-Content target\classpath.txt -Raw).Trim()
        # Out-Host: java's output goes to the console, not into a return value
        & $java @javaOpts "-Dhibernate.connection.url=$dbUrl" -cp $cp @ClassAndArgs | Out-Host
        $script:code = $LASTEXITCODE
    } finally {
        Set-Location ..
    }
}

# Java prints UTF-8; let the console decode it as UTF-8 too (restored at the end)
$originalEncoding = [Console]::OutputEncoding
try { [Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false } catch { }

# run from the repository folder, and return the caller to their folder at the end
Push-Location $PSScriptRoot
try {
    if ($Command -eq "course") {
        Reset-Database
        Write-Title "CourseRunner: every lesson, each on empty tables"
        Invoke-Class @("com.dmitry.runner.CourseRunner")
    } elseif ($Command -like "lesson*" -or $Command -eq "fixes2026") {
        Reset-Database
        Write-Title "CourseRunner $Command"
        Invoke-Class @("com.dmitry.runner.CourseRunner", $Command)
    } elseif ($Command -eq "list") {
        Invoke-Class @("com.dmitry.runner.CourseRunner", "list")
    } elseif ($Command -eq "runner") {
        Reset-Database
        Write-Title "HibernateRunner (the last main of the course)"
        Invoke-Class @("com.dmitry.runner.HibernateRunner")
    } elseif ($Command -eq "test") {
        Start-Database
        if ($script:code -eq 0) {
            Set-Location hibernate
            & .\mvnw.cmd -B test "-Dhibernate.connection.url=$dbUrl"
            $script:code = $LASTEXITCODE
            Set-Location ..
        }
    } elseif ($Command -eq "reset") {
        Reset-Database
        if ($script:code -eq 0) { Write-Host "Tables re-created (empty)." }
    } elseif ($Command -eq "stop") {
        Invoke-Step { docker compose down }
    } else {
        Write-Host "Unknown command: $Command (expected: course, lessonN, list, runner, test, reset, stop)"
        $script:code = 2
    }
} finally {
    Pop-Location
    try { [Console]::OutputEncoding = $originalEncoding } catch { }
}
exit $script:code

$projectRoot = Join-Path $PSScriptRoot 'JAVA PROJECT\GYM MANAGEMENT SYSTEM'
$srcDir = Join-Path $projectRoot 'src'
$outDir = Join-Path $projectRoot 'out\build-check'
$jarPath = Join-Path $PSScriptRoot 'JAVA PROJECT\lib\mysql-connector-j-9.6.0.jar'
$dbUrl = if ($env:GYM_DB_URL) { $env:GYM_DB_URL } else { 'jdbc:mysql://localhost:3306/gym_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata' }
$dbUser = if ($env:GYM_DB_USER) { $env:GYM_DB_USER } else { 'root' }
$dbPassword = if ($env:GYM_DB_PASSWORD) { $env:GYM_DB_PASSWORD } else { 'jcet' }

function Get-JavaTool([string]$toolName) {
    $command = Get-Command $toolName -ErrorAction SilentlyContinue
    if ($command) {
        return $command.Source
    }

    $ideaJbr = Join-Path ${env:ProgramFiles} 'JetBrains\IntelliJ IDEA 2025.3.4\jbr\bin'
    $candidate = Join-Path $ideaJbr "$toolName.exe"
    if (Test-Path $candidate) {
        return $candidate
    }

    throw "Unable to find $toolName. Install a JDK or open the project in IntelliJ IDEA."
}

$javac = Get-JavaTool 'javac'
$java = Get-JavaTool 'java'

if (-not (Test-Path $outDir)) {
    New-Item -ItemType Directory -Path $outDir | Out-Null
}

$sources = Get-ChildItem $srcDir -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $sources) {
    throw 'No Java source files were found.'
}

& $javac -cp $jarPath -d $outDir $sources
if ($LASTEXITCODE -ne 0) {
    throw 'Compilation failed.'
}

& $java "-Dgym.db.url=$dbUrl" "-Dgym.db.user=$dbUser" "-Dgym.db.password=$dbPassword" -cp "$outDir;$jarPath" Main

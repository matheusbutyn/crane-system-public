$ErrorActionPreference = "Stop"

$baseDir = $PSScriptRoot
if (-not $baseDir) { $baseDir = (Get-Location).Path }
[System.IO.Directory]::SetCurrentDirectory($baseDir)

$jdkBin = "C:\Program Files\Java\jdk-21.0.12\bin"
$javac = Join-Path $jdkBin "javac.exe"
$java = Join-Path $jdkBin "java.exe"
$jar = Join-Path $jdkBin "jar.exe"
$jlink = Join-Path $jdkBin "jlink.exe"
$csc = "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
$pgRoot = "C:\Program Files\PostgreSQL\17"
$m2 = "C:\Users\User\.m2\repository"

$targetDir = Join-Path $baseDir "target"
$targetClasses = Join-Path $targetDir "classes"
$distDir = Join-Path $baseDir "dist"
$appImageDir = Join-Path $distDir "CraneSystem"
$appJarDir = Join-Path $appImageDir "app"
$runtimeDir = Join-Path $appImageDir "runtime"
$launcherOut = Join-Path $appImageDir "CraneSystem.exe"
$instaladorOut = Join-Path $distDir "Instalador_CraneSystem.exe"

Write-Host "=== 1. Compilando codigo-fonte do sistema ==="
powershell -ExecutionPolicy Bypass -File (Join-Path $baseDir "compile.ps1")
if ($LASTEXITCODE -ne 0) { throw "Falha na compilacao do projeto." }

Write-Host "=== 2. Gerando icone (.ico) e codigos-fonte C# (.cs) ==="
$installerSource = Join-Path $baseDir "src\test\java\com\cranesystem\crane\installer\ConstrutorInstalador.java"
& $javac -encoding UTF-8 -d $targetClasses $installerSource
if ($LASTEXITCODE -ne 0) { throw "Falha ao compilar ConstrutorInstalador." }

& $java "-Dfile.encoding=UTF-8" -cp $targetClasses com.cranesystem.crane.installer.ConstrutorInstalador
if ($LASTEXITCODE -ne 0) { throw "Falha ao executar ConstrutorInstalador." }

Remove-Item -Path (Join-Path $targetClasses "com\cranesystem\crane\installer") -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "=== 3. Preparando diretorio da aplicacao portatil (dist\CraneSystem) ==="
$oldPgCtl = Join-Path $appImageDir "pgsql\bin\pg_ctl.exe"
$oldPgData = Join-Path $appImageDir "pgdata"
try {
    if ((Test-Path $oldPgCtl) -and (Test-Path $oldPgData -ErrorAction SilentlyContinue)) {
        & $oldPgCtl -D $oldPgData stop -m immediate 2>&1 | Out-Null
    }
} catch {}
if (Test-Path $distDir) { Remove-Item $distDir -Recurse -Force }
New-Item -ItemType Directory -Path $appJarDir -Force | Out-Null

Write-Host "=== 4. Criando JRE 21 embutido com jlink ==="
& $jlink `
    --add-modules "java.se,jdk.unsupported,jdk.unsupported.desktop,jdk.crypto.ec,jdk.crypto.mscapi,jdk.charsets,jdk.localedata,jdk.zipfs,jdk.accessibility,jdk.jsobject,jdk.xml.dom" `
    --output $runtimeDir `
    --strip-debug `
    --no-man-pages `
    --no-header-files

if ($LASTEXITCODE -ne 0) { throw "Falha ao criar runtime Java com jlink." }

Write-Host "=== 5. Empacotando JAR principal e dependencias em app\ ==="
$mainJar = Join-Path $appJarDir "crane-system.jar"
& $jar --create --file $mainJar --main-class com.cranesystem.crane.Launcher -C $targetClasses .
if ($LASTEXITCODE -ne 0) { throw "Falha ao criar crane-system.jar." }

$runtimeJars = @(
    "$m2\org\openjfx\javafx-base\21.0.11\javafx-base-21.0.11-win.jar",
    "$m2\org\openjfx\javafx-base\21.0.11\javafx-base-21.0.11.jar",
    "$m2\org\openjfx\javafx-controls\21.0.11\javafx-controls-21.0.11-win.jar",
    "$m2\org\openjfx\javafx-controls\21.0.11\javafx-controls-21.0.11.jar",
    "$m2\org\openjfx\javafx-fxml\21.0.11\javafx-fxml-21.0.11-win.jar",
    "$m2\org\openjfx\javafx-fxml\21.0.11\javafx-fxml-21.0.11.jar",
    "$m2\org\openjfx\javafx-graphics\21.0.11\javafx-graphics-21.0.11-win.jar",
    "$m2\org\openjfx\javafx-graphics\21.0.11\javafx-graphics-21.0.11.jar",
    "$m2\org\openjfx\javafx-swing\21\javafx-swing-21-win.jar",
    "$m2\org\openjfx\javafx-swing\21\javafx-swing-21.jar",
    "$m2\org\postgresql\postgresql\42.7.5\postgresql-42.7.5.jar",
    "$m2\org\checkerframework\checker-qual\3.48.3\checker-qual-3.48.3.jar",
    "$m2\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar",
    "$m2\org\controlsfx\controlsfx\11.1.2\controlsfx-11.1.2.jar",
    "$m2\com\openhtmltopdf\openhtmltopdf-core\1.0.10\openhtmltopdf-core.jar",
    "$m2\com\openhtmltopdf\openhtmltopdf-core\1.0.10\openhtmltopdf-core-1.0.10.jar",
    "$m2\com\openhtmltopdf\openhtmltopdf-pdfbox\1.0.10\openhtmltopdf-pdfbox-1.0.10.jar",
    "$m2\org\apache\pdfbox\fontbox\2.0.24\fontbox-2.0.24.jar",
    "$m2\org\apache\pdfbox\pdfbox\2.0.24\pdfbox-2.0.24.jar",
    "$m2\org\apache\pdfbox\xmpbox\2.0.24\xmpbox-2.0.24.jar",
    "$m2\de\rototor\pdfbox\graphics2d\0.32\graphics2d-0.32.jar",
    "$m2\commons-logging\commons-logging\1.2\commons-logging-1.2.jar"
)

foreach ($rj in $runtimeJars) {
    if (Test-Path $rj) {
        Copy-Item $rj -Destination $appJarDir -Force
    }
}

Write-Host "=== 6. Compilando executavel nativo (dist\CraneSystem\CraneSystem.exe) ==="
$iconFile = Join-Path $targetDir "icone_janela.ico"
$launcherManifest = Join-Path $targetDir "launcher.manifest"
$launcherCs = Join-Path $targetDir "LauncherCraneSystem.cs"
& $csc `
    /target:winexe `
    /out:$launcherOut `
    /win32icon:$iconFile `
    /win32manifest:$launcherManifest `
    /r:System.dll `
    /r:System.Windows.Forms.dll `
    $launcherCs

if ($LASTEXITCODE -ne 0) { throw "Falha ao compilar CraneSystem.exe." }

function Obter-Ou-CriarCertificadoCodeSigning {
    $subject = "CN=Crane System, O=Crane System, C=BR"
    $cert = Get-ChildItem Cert:\CurrentUser\My -CodeSigningCert -ErrorAction SilentlyContinue |
        Where-Object { $_.Subject -eq $subject -and $_.NotAfter -gt (Get-Date) } |
        Select-Object -First 1

    if (-not $cert) {
        $cert = New-SelfSignedCertificate `
            -Type CodeSigningCert `
            -Subject $subject `
            -FriendlyName "Crane System Code Signing" `
            -KeyAlgorithm RSA `
            -KeyLength 2048 `
            -HashAlgorithm SHA256 `
            -CertStoreLocation "Cert:\CurrentUser\My" `
            -NotAfter (Get-Date).AddYears(10)
    }

    foreach ($storePath in @("Cert:\CurrentUser\Root", "Cert:\CurrentUser\TrustedPublisher")) {
        try {
            $store = Get-Item $storePath
            $store.Open("ReadWrite")
            if (-not ($store.Certificates | Where-Object { $_.Thumbprint -eq $cert.Thumbprint })) {
                $store.Add($cert)
            }
            $store.Close()
        } catch {}
    }
    return $cert
}

function Assinar-Executavel([string]$caminhoExe, $cert) {
    if ($null -ne $cert -and (Test-Path $caminhoExe)) {
        try {
            Unblock-File -Path $caminhoExe -ErrorAction SilentlyContinue
            Set-AuthenticodeSignature -FilePath $caminhoExe -Certificate $cert -HashAlgorithm SHA256 | Out-Null
            Write-Host "Assinatura digital Authenticode aplicada em: $caminhoExe"
        } catch {
            Write-Warning "Nao foi possivel assinar $caminhoExe : $_"
        }
    }
}

$certAssinatura = $null
try {
    $certAssinatura = Obter-Ou-CriarCertificadoCodeSigning
    Assinar-Executavel $launcherOut $certAssinatura
} catch {
    Write-Warning "Aviso: falha ao preparar certificado de assinatura local: $_"
}

Write-Host "=== 7. Incorporando PostgreSQL portatil e scripts SQL (UTF-8) ==="
$pgDest = Join-Path $appImageDir "pgsql"
$pgBinDest = Join-Path $pgDest "bin"
$pgLibDest = Join-Path $pgDest "lib"
$pgShareDest = Join-Path $pgDest "share"

New-Item -ItemType Directory -Path $pgBinDest -Force | Out-Null
New-Item -ItemType Directory -Path $pgLibDest -Force | Out-Null
New-Item -ItemType Directory -Path $pgShareDest -Force | Out-Null

Get-ChildItem -Path (Join-Path $pgRoot "bin") -File | Where-Object {
    $_.Name -notlike "wx*" -and $_.Name -ne "stackbuilder.exe"
} | ForEach-Object {
    Copy-Item $_.FullName -Destination $pgBinDest -Force
}

# Incorporar DLLs do Microsoft Visual C++ Runtime (MSVC 140) para execucao portatil em maquinas limpas e VMs
$vcDlls = @(
    "vcruntime140.dll",
    "vcruntime140_1.dll",
    "msvcp140.dll",
    "msvcp140_1.dll",
    "msvcp140_2.dll",
    "msvcp140_atomic_wait.dll",
    "msvcp140_codecvt_ids.dll"
)
foreach ($vcd in $vcDlls) {
    $srcVc = Join-Path "C:\Windows\System32" $vcd
    if (Test-Path $srcVc) {
        Copy-Item $srcVc -Destination $pgBinDest -Force
        Copy-Item $srcVc -Destination (Join-Path $runtimeDir "bin") -Force -ErrorAction SilentlyContinue
    }
}

Get-ChildItem -Path (Join-Path $pgRoot "lib") -Filter "*.dll" -File | ForEach-Object {
    Copy-Item $_.FullName -Destination $pgLibDest -Force
}

Get-ChildItem -Path (Join-Path $pgRoot "share") -File | ForEach-Object {
    Copy-Item $_.FullName -Destination $pgShareDest -Force
}
foreach ($subShare in @("extension", "timezone", "timezonesets", "tsearch_data")) {
    $srcSub = Join-Path (Join-Path $pgRoot "share") $subShare
    if (Test-Path $srcSub) {
        Copy-Item $srcSub -Destination (Join-Path $pgShareDest $subShare) -Recurse -Force
    }
}

Copy-Item (Join-Path $baseDir "scripts") -Destination (Join-Path $appImageDir "scripts") -Recurse -Force

$manualHtml = Join-Path $baseDir "src\main\resources\ajuda\manual_usuario.html"
if (Test-Path $manualHtml) {
    Copy-Item $manualHtml -Destination (Join-Path $appImageDir "manual_usuario.html") -Force
}

$configDest = Join-Path $appImageDir "config"
New-Item -ItemType Directory -Path $configDest -Force | Out-Null

$textosPadrao = Join-Path $baseDir "config\textos-padrao.json"
if (Test-Path $textosPadrao) {
    Copy-Item $textosPadrao -Destination (Join-Path $configDest "textos-padrao.json") -Force
}

if ($null -ne $certAssinatura) {
    try {
        Export-Certificate -Cert $certAssinatura -FilePath (Join-Path $configDest "crane_publisher.cer") -Force | Out-Null
    } catch {}
}

$instalacaoProps = Join-Path $configDest "instalacao.properties"
[System.IO.File]::WriteAllText($instalacaoProps, "carregar_dados_teste=true`r`n", (New-Object System.Text.UTF8Encoding($false)))

Write-Host "=== 8. Compactando pacote de instalacao (payload.zip) ==="
Add-Type -AssemblyName System.IO.Compression.FileSystem
$payloadZip = Join-Path $targetDir "payload.zip"
if (Test-Path $payloadZip) { Remove-Item $payloadZip -Force }
[System.IO.Compression.ZipFile]::CreateFromDirectory($appImageDir, $payloadZip, [System.IO.Compression.CompressionLevel]::Optimal, $false)

Write-Host "=== 9. Compilando instalador grafico (dist\Instalador_CraneSystem.exe) ==="
$installerManifest = Join-Path $targetDir "instalador.manifest"
$installerCs = Join-Path $targetDir "InstaladorCraneSystem.cs"

& $csc `
    /target:winexe `
    /out:$instaladorOut `
    /win32icon:$iconFile `
    /win32manifest:$installerManifest `
    /resource:"$payloadZip,CranePayload.zip" `
    /r:System.dll `
    /r:System.Drawing.dll `
    /r:System.Windows.Forms.dll `
    /r:System.IO.Compression.dll `
    /r:System.IO.Compression.FileSystem.dll `
    $installerCs

if ($LASTEXITCODE -ne 0) { throw "Falha ao compilar Instalador_CraneSystem.exe." }

Remove-Item $payloadZip -Force -ErrorAction SilentlyContinue

if ($null -ne $certAssinatura) {
    Assinar-Executavel $instaladorOut $certAssinatura
    try {
        $cerPath = Join-Path $distDir "Certificado_CraneSystem.cer"
        Export-Certificate -Cert $certAssinatura -FilePath $cerPath -Force | Out-Null
    } catch {}
}

Write-Host "=== CONCLUIDO COM SUCESSO! ==="
Write-Host "Executavel portatil: $launcherOut"
Write-Host "Instalador completo: $instaladorOut"

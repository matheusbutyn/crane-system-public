$jars = (Get-ChildItem -Path "C:\Users\User\.m2\repository" -Recurse -Filter "*.jar" | Select-Object -ExpandProperty FullName) -join ";"
$cp = "target/classes;" + $jars
$files = Get-ChildItem -Path "src/main/java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$javac = "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"

& $javac -encoding UTF-8 -cp $cp -d target/classes $files
if ($LASTEXITCODE -eq 0) {
    if (Test-Path "src/main/resources") {
        Copy-Item -Path "src/main/resources/*" -Destination "target/classes" -Recurse -Force
    }
    Write-Output "COMPILATION SUCCESSFUL!"
} else {
    Write-Output "COMPILATION FAILED: $LASTEXITCODE"
}


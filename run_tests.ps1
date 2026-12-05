$jars = (Get-ChildItem -Path "C:\Users\User\.m2\repository" -Recurse -Filter "*.jar" | Select-Object -ExpandProperty FullName) -join ";"
$cp = "target/classes;target/test-classes;" + $jars
$files = Get-ChildItem -Path "src/test/java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$javac = "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
$java = "C:\Program Files\Java\jdk-21.0.12\bin\java.exe"

& $javac -encoding UTF-8 -cp $cp -d target/test-classes $files
if ($LASTEXITCODE -eq 0) {
    & $java -cp $cp org.junit.runner.JUnitCore com.moove.crane.controller.CardTest com.moove.crane.AppTest com.moove.crane.services.MotorCalculoPlanoRiggingTest com.moove.crane.services.RascunhoPlanoServiceTest com.moove.crane.services.LimiarConsistenciaBancoTest com.moove.crane.controller.DescricoesAdicionaisGuindasteTest com.moove.crane.utils.ConversorNumericoUtilsTest com.moove.crane.controller.TipoSoloEIdentificacaoTest com.moove.crane.utils.FormatadorTextoUtilsTest com.moove.crane.entity.AssinaturaResponsavelTest
}

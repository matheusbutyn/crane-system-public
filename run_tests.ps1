$jars = (Get-ChildItem -Path "C:\Users\User\.m2\repository" -Recurse -Filter "*.jar" | Select-Object -ExpandProperty FullName) -join ";"
$cp = "target/classes;target/test-classes;" + $jars
$files = Get-ChildItem -Path "src/test/java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
$javac = "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
$java = "C:\Program Files\Java\jdk-21.0.12\bin\java.exe"

& $javac -encoding UTF-8 -cp $cp -d target/test-classes $files
if ($LASTEXITCODE -eq 0) {
    & $java -cp $cp org.junit.runner.JUnitCore com.cranesystem.crane.controller.CardTest com.cranesystem.crane.AppTest com.cranesystem.crane.services.MotorCalculoPlanoRiggingTest com.cranesystem.crane.services.RascunhoPlanoServiceTest com.cranesystem.crane.services.LimiarConsistenciaBancoTest com.cranesystem.crane.controller.DescricoesAdicionaisGuindasteTest com.cranesystem.crane.utils.ConversorNumericoUtilsTest com.cranesystem.crane.controller.TipoSoloEIdentificacaoTest com.cranesystem.crane.utils.FormatadorTextoUtilsTest com.cranesystem.crane.entity.AssinaturaResponsavelTest
}

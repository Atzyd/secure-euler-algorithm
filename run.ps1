# EulerCryptoLab — Script PowerShell (Windows)

Write-Host ""
Write-Host "  EulerCryptoLab · Compilando..." -ForegroundColor Cyan
Write-Host ""

New-Item -ItemType Directory -Force -Path "out" | Out-Null

$sources = @(
  "src\main\java\com\eulerlab\core\EulerMath.java",
  "src\main\java\com\eulerlab\memory\EscudoMemoria.java",
  "src\main\java\com\eulerlab\timing\EscudoTiempoConstante.java",
  "src\main\java\com\eulerlab\rsa\SimuladorRSA.java",
  "src\main\java\com\eulerlab\demo\ConsolaVisual.java",
  "src\main\java\com\eulerlab\demo\Main.java",
  "src\test\java\com\eulerlab\EulerLabTests.java"
)

javac -d out $sources

if ($LASTEXITCODE -eq 0) {
  Write-Host "  Compilacion exitosa " -ForegroundColor Green
  Write-Host ""
  $resp = Read-Host "  Ejecutar tests primero? (s/n)"
  if ($resp -eq "s") {
    java -cp out com.eulerlab.EulerLabTests
    Write-Host ""
    Read-Host "  Presiona ENTER para continuar al demo"
  }
  java -cp out com.eulerlab.demo.Main
} else {
  Write-Host "  Error de compilacion. Verifica Java 17+" -ForegroundColor Red
}

#!/bin/bash
# EulerCryptoLab — Script de compilación y ejecución

echo ""
echo "  EulerCryptoLab · Compilando..."
echo ""

mkdir -p out

javac -d out \
  src/main/java/com/eulerlab/core/EulerMath.java \
  src/main/java/com/eulerlab/memory/EscudoMemoria.java \
  src/main/java/com/eulerlab/timing/EscudoTiempoConstante.java \
  src/main/java/com/eulerlab/rsa/SimuladorRSA.java \
  src/main/java/com/eulerlab/demo/ConsolaVisual.java \
  src/main/java/com/eulerlab/demo/Main.java \
  src/test/java/com/eulerlab/EulerLabTests.java

if [ $? -eq 0 ]; then
  echo "  Compilación exitosa ✓"
  echo ""
  echo "  ¿Ejecutar tests primero? (s/n)"
  read resp
  if [ "$resp" = "s" ]; then
    java -cp out com.eulerlab.EulerLabTests
    echo ""
    echo "  Presiona ENTER para continuar al demo..."
    read
  fi
  java -cp out com.eulerlab.demo.Main
else
  echo "  Error de compilación. Verifica que tienes Java 17+"
fi

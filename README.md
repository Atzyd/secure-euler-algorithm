# EulerCryptoLab
### Teorema de Euler aplicado a Criptografía RSA
> Presentación de Análisis Numérico · Ingeniería de Sistemas

---

## ¿Qué contiene este proyecto?

| Paquete | Clase | Descripción |
|---|---|---|
| `core` | `EulerMath` | Motor matemático: gcd, φ(n), modpow, verificación |
| `rsa` | `SimuladorRSA` | Generación de claves, cifrado y descifrado RSA |
| `memory` | `EscudoMemoria` | `char[]` vs `String` — seguridad en RAM |
| `timing` | `EscudoTiempoConstante` | XOR+OR para prevenir side-channel attacks |
| `demo` | `Main` | Punto de entrada interactivo |
| `demo` | `ConsolaVisual` | Renderizador de consola con colores ANSI |
| `test` | `EulerLabTests` | Suite de tests unitarios |

---

## Cómo ejecutar

### Opción A — IntelliJ IDEA (recomendado para presentación)

```
1. Abrir IntelliJ IDEA
2. File → Open → seleccionar carpeta EulerCryptoLab/
3. Clic derecho en src/main/java/ → Mark Directory As → Sources Root
4. Clic derecho en src/test/java/ → Mark Directory As → Test Sources Root
5. Abrir Main.java
6. Clic derecho → Run 'Main.main()'
```

Para los tests:
```
Abrir EulerLabTests.java → Clic derecho → Run 'EulerLabTests.main()'
```

### Opción B — Terminal (cualquier OS con Java 17+)

```bash
# Compilar todo
javac -d out \
  src/main/java/com/eulerlab/core/EulerMath.java \
  src/main/java/com/eulerlab/memory/EscudoMemoria.java \
  src/main/java/com/eulerlab/timing/EscudoTiempoConstante.java \
  src/main/java/com/eulerlab/rsa/SimuladorRSA.java \
  src/main/java/com/eulerlab/demo/ConsolaVisual.java \
  src/main/java/com/eulerlab/demo/Main.java \
  src/test/java/com/eulerlab/EulerLabTests.java

# Ejecutar demo principal
java -cp out com.eulerlab.demo.Main

# Ejecutar tests
java -cp out com.eulerlab.EulerLabTests
```

### Opción C — Script automático (Linux/Mac)

```bash
chmod +x run.sh && ./run.sh
```

### Opción D — Windows PowerShell

```powershell
.\run.ps1
```

---

## Módulos del demo

```
[1] Demo completo      → Todos los módulos en secuencia
[2] Teorema de Euler   → Verificación a^φ(n) ≡ 1 (mod n)
[3] Simulador RSA      → Generación de claves, cifrado, descifrado
[4] Escudo de Memoria  → char[] vs String en RAM
[5] Tiempo Constante   → Prevención de timing attacks
[6] Demo personalizado → Ingresa tus propios valores
```

---

## Requisitos

- **Java 17+** (usa records y text blocks)
- Sin dependencias externas — solo `java.math.BigInteger`
- Compatible con IntelliJ IDEA, Eclipse, VS Code + Extension Pack for Java

---

## Estructura del proyecto

```
EulerCryptoLab/
├── src/
│   ├── main/java/com/eulerlab/
│   │   ├── core/         EulerMath.java
│   │   ├── rsa/          SimuladorRSA.java
│   │   ├── memory/       EscudoMemoria.java
│   │   ├── timing/       EscudoTiempoConstante.java
│   │   └── demo/         Main.java  ConsolaVisual.java
│   └── test/java/com/eulerlab/
│       └── EulerLabTests.java
├── README.md
├── run.sh
└── run.ps1
```

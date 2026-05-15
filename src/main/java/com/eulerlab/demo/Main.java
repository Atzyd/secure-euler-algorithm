package com.eulerlab.demo;

import com.eulerlab.memory.EscudoMemoria;
import com.eulerlab.rsa.SimuladorRSA;
import com.eulerlab.timing.EscudoTiempoConstante;

import java.util.Scanner;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║                   EULER CRYPTO LAB                           ║
 * ║              Punto de entrada principal                      ║
 * ║                                                              ║
 * ║  Ejecuta los tres módulos de la presentación:               ║
 * ║    1. Teorema de Euler + Función Totiente                   ║
 * ║    2. Simulador RSA completo                                 ║
 * ║    3. Escudo de Memoria (char[] vs String)                  ║
 * ║    4. Escudo de Tiempo Constante (XOR + OR)                 ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * CÓMO EJECUTAR:
 *   javac -d out src/main/java/com/eulerlab/**\/*.java
 *   java -cp out com.eulerlab.demo.Main
 *
 *   O desde IntelliJ: clic derecho sobre Main → Run 'Main.main()'
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ConsolaVisual.banner();

        System.out.println(ConsolaVisual.CYAN +
            "  Selecciona el modo de ejecución:\n" + ConsolaVisual.RESET);
        System.out.println("    [1] Demo completo (todos los módulos)");
        System.out.println("    [2] Solo Teorema de Euler + φ(n)");
        System.out.println("    [3] Solo Simulador RSA");
        System.out.println("    [4] Solo Escudo de Memoria");
        System.out.println("    [5] Solo Tiempo Constante (side-channel)");
        System.out.println("    [6] Demo personalizado — ingresa tus propios valores");
        System.out.print("\n  Opción: ");

        String opcion = "1";
        try {
            opcion = scanner.nextLine().trim();
        } catch (Exception e) {
            opcion = "1";
        }

        switch (opcion) {
            case "1" -> demoCompleto();
            case "2" -> demoEuler();
            case "3" -> SimuladorRSA.ejecutarDemo();
            case "4" -> EscudoMemoria.ejecutarDemo(1L);
            case "5" -> EscudoTiempoConstante.ejecutarDemo();
            case "6" -> demoPersonalizado(scanner);
            default  -> demoCompleto();
        }

        ConsolaVisual.pie();
        scanner.close();
    }

    // ─────────────────────────────────────────────────────────────
    // Demo completo: todos los módulos en secuencia
    // ─────────────────────────────────────────────────────────────

    private static void demoCompleto() {
        // Módulo 1: Euler
        demoEuler();
        ConsolaVisual.pausar();

        // Módulo 2: RSA
        SimuladorRSA.ejecutarDemo();
        ConsolaVisual.pausar();

        // Módulo 3: Memoria
        long resultadoEuler = 1L; // a^φ(n) mod n = 1
        EscudoMemoria.ejecutarDemo(resultadoEuler);
        ConsolaVisual.pausar();

        // Módulo 4: Tiempo constante
        EscudoTiempoConstante.ejecutarDemo();
    }

    // ─────────────────────────────────────────────────────────────
    // Demo Euler con múltiples ejemplos
    // ─────────────────────────────────────────────────────────────

    private static void demoEuler() {
        ConsolaVisual.seccion("MÓDULO 1 — Teorema de Euler · a^φ(n) ≡ 1 (mod n)");

        System.out.println(ConsolaVisual.DIM +
            "\n  El Teorema de Euler es la base matemática de RSA." +
            "\n  Verificamos tres ejemplos con distintos valores.\n" +
            ConsolaVisual.RESET);

        // Ejemplo 1: clásico
        ConsolaVisual.subseccion("Ejemplo 1 — a=7, n=15 (φ(15)=8)");
        ConsolaVisual.mostrarVerificacionEuler(7, 15);

        // Ejemplo 2: módulo primo
        ConsolaVisual.subseccion("Ejemplo 2 — a=3, n=11 (primo, φ(11)=10)");
        ConsolaVisual.mostrarVerificacionEuler(3, 11);

        // Ejemplo 3: caso más grande
        ConsolaVisual.subseccion("Ejemplo 3 — a=17, n=36 (φ(36)=12)");
        ConsolaVisual.mostrarVerificacionEuler(17, 36);

        // Ejemplo 4: no son coprimos (falla el teorema)
        ConsolaVisual.subseccion("Ejemplo 4 — a=6, n=9 (NO coprimos — gcd=3)");
        ConsolaVisual.mostrarVerificacionEuler(6, 9);
    }

    // ─────────────────────────────────────────────────────────────
    // Demo personalizado con valores del usuario
    // ─────────────────────────────────────────────────────────────

    private static void demoPersonalizado(Scanner scanner) {
        ConsolaVisual.seccion("DEMO PERSONALIZADO");

        try {
            System.out.print("\n  Ingresa a (base): ");
            long a = Long.parseLong(scanner.nextLine().trim());

            System.out.print("  Ingresa n (módulo): ");
            long n = Long.parseLong(scanner.nextLine().trim());

            ConsolaVisual.mostrarVerificacionEuler(a, n);

            System.out.println();
            System.out.print("  ¿Ejecutar también RSA con estos valores? (s/n): ");
            String resp = scanner.nextLine().trim().toLowerCase();
            if (resp.equals("s")) {
                System.out.print("  Ingresa primo p: ");
                long p = Long.parseLong(scanner.nextLine().trim());
                System.out.print("  Ingresa primo q: ");
                long q = Long.parseLong(scanner.nextLine().trim());

                try {
                    SimuladorRSA.ParDeClaves claves = SimuladorRSA.generarClaves(p, q);
                    System.out.println("\n  Claves generadas:");
                    System.out.println("    n = " + claves.publica().n());
                    System.out.println("    e = " + claves.publica().e());
                    System.out.println("    d = " + claves.privada().d());
                    System.out.println("    φ(n) = " + claves.phi());

                    System.out.print("\n  Mensaje a cifrar (entero < " + claves.publica().n() + "): ");
                    long m = Long.parseLong(scanner.nextLine().trim());
                    long c = SimuladorRSA.cifrar(m, claves.publica());
                    long d = SimuladorRSA.descifrar(c, claves.privada());

                    System.out.println("\n  Original:   " + m);
                    System.out.println("  Cifrado:    " + c);
                    System.out.println("  Descifrado: " + d);
                    System.out.println("  " + (m == d ? ConsolaVisual.VERDE + "✓ RSA CORRECTO" : ConsolaVisual.ROJO + "✗ ERROR") + ConsolaVisual.RESET);

                } catch (Exception ex) {
                    ConsolaVisual.error(ex.getMessage());
                }
            }

        } catch (NumberFormatException e) {
            ConsolaVisual.error("Valor inválido. Por favor ingresa enteros.");
        }
    }
}

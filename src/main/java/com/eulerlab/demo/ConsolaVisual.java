package com.eulerlab.demo;

import com.eulerlab.core.EulerMath;

import java.util.List;

/**
 * Renderizador de consola para la presentación.
 * Produce salida visual clara y profesional en terminal.
 */
public final class ConsolaVisual {

    private ConsolaVisual() {}

    // Colores ANSI
    public static final String RESET  = "\u001B[0m";
    public static final String ROJO   = "\u001B[31m";
    public static final String VERDE  = "\u001B[32m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String AZUL   = "\u001B[34m";
    public static final String CYAN   = "\u001B[36m";
    public static final String BLANCO = "\u001B[37m";
    public static final String NEGRITA = "\u001B[1m";
    public static final String DIM    = "\u001B[2m";

    private static final int ANCHO = 60;

    public static void banner() {
        System.out.println(CYAN + NEGRITA);
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                                                          ║");
        System.out.println("║       EULER CRYPTO LAB  ·  Análisis Numérico            ║");
        System.out.println("║       Teorema de Euler aplicado a Criptografía RSA       ║");
        System.out.println("║                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    public static void seccion(String titulo) {
        System.out.println("\n" + AZUL + NEGRITA + "━".repeat(ANCHO) + RESET);
        System.out.println(AZUL + NEGRITA + "  " + titulo + RESET);
        System.out.println(AZUL + "━".repeat(ANCHO) + RESET);
    }

    public static void subseccion(String titulo) {
        System.out.println("\n" + CYAN + "  ▸ " + titulo + RESET);
    }

    public static void ok(String msg) {
        System.out.println(VERDE + "  ✓ " + msg + RESET);
    }

    public static void error(String msg) {
        System.out.println(ROJO + "  ✗ " + msg + RESET);
    }

    public static void info(String msg) {
        System.out.println(DIM + "    " + msg + RESET);
    }

    public static void formula(String msg) {
        System.out.println(AMARILLO + "  " + msg + RESET);
    }

    public static void mostrarVerificacionEuler(long a, long n) {
        EulerMath.ResultadoEuler res = EulerMath.verificar(a, n);

        seccion("Verificación del Teorema de Euler");
        formula("Teorema: a^φ(n) ≡ 1 (mod n),  si gcd(a,n) = 1");

        System.out.println();
        info("Parámetros de entrada:");
        System.out.println("    a = " + NEGRITA + a + RESET);
        System.out.println("    n = " + NEGRITA + n + RESET);

        System.out.println();
        info("Paso 1 — Verificar coprimalidad:");
        if (res.gcd() == 1) {
            ok("gcd(" + a + ", " + n + ") = 1  → son coprimos ✓");
        } else {
            error("gcd(" + a + ", " + n + ") = " + res.gcd() + " → NO son coprimos");
            System.out.println("  El teorema no aplica con estos valores.");
            return;
        }

        System.out.println();
        info("Paso 2 — Calcular φ(" + n + "):");
        if (!res.coprimos().isEmpty()) {
            System.out.println("    Coprimos de " + n + ": " + formatearLista(res.coprimos()));
            ok("φ(" + n + ") = " + res.phiN() + " coprimos");
        } else {
            ok("φ(" + n + ") = " + res.phiN());
        }

        System.out.println();
        info("Paso 3 — Calcular " + a + "^" + res.phiN() + " mod " + n + ":");
        formula("  " + a + "^" + res.phiN() + " mod " + n + " = " + res.resultado());

        System.out.println();
        if (res.verificado()) {
            System.out.println(VERDE + NEGRITA + "  ╔══════════════════════════════════════════╗");
            System.out.println("  ║  " + res.resumen() + "  ║");
            System.out.println("  ╚══════════════════════════════════════════╝" + RESET);
        } else {
            System.out.println(ROJO + "  " + res.resumen() + RESET);
        }
    }

    private static String formatearLista(List<Long> lista) {
        if (lista.size() <= 12) return lista.toString();
        return lista.subList(0, 12).toString().replace("]", "") + ", ...]";
    }

    public static void pausar() {
        try {
            System.out.println(DIM + "\n  [Presiona ENTER para continuar...]" + RESET);
            System.in.read();
            while (System.in.available() > 0) System.in.read();
        } catch (Exception ignored) {}
    }

    public static void pie() {
        System.out.println("\n" + DIM + "  ".repeat(10) +
            "EulerCryptoLab · Presentación Académica" + RESET);
        System.out.println();
    }
}

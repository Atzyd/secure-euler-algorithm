package com.eulerlab.core;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║           EULER MATH ENGINE — Teorema de Euler               ║
 * ║   a^φ(n) ≡ 1 (mod n)  si gcd(a, n) = 1                     ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Motor matemático central que implementa:
 *   - Función Totiente de Euler φ(n)
 *   - Algoritmo de Euclides para gcd
 *   - Exponenciación modular (square-and-multiply)
 *   - Verificación completa del teorema
 */
public final class EulerMath {

    private EulerMath() {}

    // ─────────────────────────────────────────────────────────────
    // 1. MÁXIMO COMÚN DIVISOR — Algoritmo de Euclides
    // ─────────────────────────────────────────────────────────────

    /**
     * Calcula gcd(a, b) usando el Algoritmo de Euclides.
     * Complejidad: O(log(min(a,b)))
     */
    public static long gcd(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    /**
     * Verifica si dos números son coprimos (gcd = 1).
     * Esta es la CONDICIÓN OBLIGATORIA del Teorema de Euler.
     */
    public static boolean sonCoprimos(long a, long n) {
        return gcd(a, n) == 1;
    }

    // ─────────────────────────────────────────────────────────────
    // 2. FUNCIÓN TOTIENTE DE EULER — φ(n)
    // ─────────────────────────────────────────────────────────────

    /**
     * Calcula φ(n): cantidad de enteros en [1, n-1] coprimos con n.
     *
     * Fórmula eficiente basada en factorización:
     *   φ(n) = n × ∏(1 - 1/p) para cada primo p que divide n
     *
     * Ejemplo: φ(15) = 15 × (1-1/3) × (1-1/5) = 8
     */
    public static long phi(long n) {
        if (n <= 0) throw new IllegalArgumentException("n debe ser > 0");
        long resultado = n;
        long temp = n;
        for (long p = 2; p * p <= temp; p++) {
            if (temp % p == 0) {
                while (temp % p == 0) temp /= p;
                resultado -= resultado / p;
            }
        }
        if (temp > 1) resultado -= resultado / temp;
        return resultado;
    }

    /**
     * Lista todos los coprimos de n menores que n.
     * Útil para visualización educativa.
     */
    public static List<Long> listarCoprimos(long n) {
        List<Long> coprimos = new ArrayList<>();
        for (long i = 1; i < n; i++) {
            if (gcd(i, n) == 1) coprimos.add(i);
        }
        return coprimos;
    }

    // ─────────────────────────────────────────────────────────────
    // 3. EXPONENCIACIÓN MODULAR — Square and Multiply
    // ─────────────────────────────────────────────────────────────

    /**
     * Calcula (base^exp) mod n de forma eficiente.
     *
     * Usa el algoritmo "square-and-multiply":
     *   - El mismo usado en implementaciones reales de RSA
     *   - Complejidad O(log exp) en lugar de O(exp)
     *   - Usa BigInteger para evitar overflow en exponentes grandes
     *
     * Ejemplo: modpow(7, 4, 15) = 7^4 mod 15 = 2401 mod 15 = 1
     */
    public static long modpow(long base, long exp, long mod) {
        if (mod == 1) return 0;
        BigInteger b = BigInteger.valueOf(base);
        BigInteger e = BigInteger.valueOf(exp);
        BigInteger m = BigInteger.valueOf(mod);
        return b.modPow(e, m).longValue();
    }

    // ─────────────────────────────────────────────────────────────
    // 4. VERIFICACIÓN COMPLETA DEL TEOREMA DE EULER
    // ─────────────────────────────────────────────────────────────

    /**
     * Ejecuta la verificación completa del Teorema de Euler
     * y retorna un resultado detallado paso a paso.
     *
     * @param a  base (debe ser coprimo con n)
     * @param n  módulo
     * @return   ResultadoEuler con todos los pasos calculados
     */
    public static ResultadoEuler verificar(long a, long n) {
        long g   = gcd(a, n);
        long phiN = phi(n);
        long resultado = modpow(a, phiN, n);
        boolean verifica = resultado == 1;
        List<Long> coprimos = n <= 100 ? listarCoprimos(n) : List.of();

        return new ResultadoEuler(a, n, g, phiN, resultado, verifica, coprimos);
    }

    // ─────────────────────────────────────────────────────────────
    // 5. RECORD DE RESULTADO
    // ─────────────────────────────────────────────────────────────

    public record ResultadoEuler(
        long a,
        long n,
        long gcd,
        long phiN,
        long resultado,
        boolean verificado,
        List<Long> coprimos
    ) {
        public String resumen() {
            return String.format(
                "%d^φ(%d) = %d^%d ≡ %d (mod %d)  →  %s",
                a, n, a, phiN, resultado, n,
                verificado ? "✓ TEOREMA VERIFICADO" : "✗ NO VERIFICA"
            );
        }
    }
}

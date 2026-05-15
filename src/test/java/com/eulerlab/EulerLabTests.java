package com.eulerlab;

import com.eulerlab.core.EulerMath;
import com.eulerlab.memory.EscudoMemoria;
import com.eulerlab.rsa.SimuladorRSA;
import com.eulerlab.timing.EscudoTiempoConstante;

/**
 * Tests unitarios manuales (sin JUnit — ejecutables con solo javac/java).
 * Validan todos los módulos del laboratorio.
 *
 * Si usas IntelliJ con JUnit 5, puedes convertir estos métodos
 * en @Test fácilmente.
 */
public class EulerLabTests {

    private static int pasados = 0;
    private static int fallidos = 0;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║         EULER CRYPTO LAB — TESTS         ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        testGcd();
        testPhi();
        testModpow();
        testEulerVerificacion();
        testRSA();
        testTimingComparaciones();
        testMemoria();

        System.out.println("\n─────────────────────────────────────────");
        System.out.println("  RESULTADO: " + pasados + " pasados, " + fallidos + " fallidos");
        System.out.println("─────────────────────────────────────────");
    }

    static void testGcd() {
        System.out.println("▸ GCD (Algoritmo de Euclides)");
        assert_(EulerMath.gcd(7, 15) == 1,   "gcd(7,15) = 1");
        assert_(EulerMath.gcd(6, 9)  == 3,   "gcd(6,9)  = 3");
        assert_(EulerMath.gcd(12, 8) == 4,   "gcd(12,8) = 4");
        assert_(EulerMath.gcd(17, 1) == 1,   "gcd(17,1) = 1");
        assert_(EulerMath.sonCoprimos(7, 15), "7 y 15 son coprimos");
        assert_(!EulerMath.sonCoprimos(6, 9), "6 y 9 NO son coprimos");
        System.out.println();
    }

    static void testPhi() {
        System.out.println("▸ Función Totiente φ(n)");
        assert_(EulerMath.phi(1)  == 1,  "φ(1)  = 1");
        assert_(EulerMath.phi(10) == 4,  "φ(10) = 4");
        assert_(EulerMath.phi(15) == 8,  "φ(15) = 8");
        assert_(EulerMath.phi(36) == 12, "φ(36) = 12");
        // Para primo p: φ(p) = p-1
        assert_(EulerMath.phi(11) == 10, "φ(11) = 10 (primo)");
        assert_(EulerMath.phi(13) == 12, "φ(13) = 12 (primo)");
        System.out.println();
    }

    static void testModpow() {
        System.out.println("▸ Exponenciación Modular");
        assert_(EulerMath.modpow(7, 4, 15)  == 1, "7^4 mod 15 = 1");
        assert_(EulerMath.modpow(3, 10, 11) == 1, "3^10 mod 11 = 1");
        assert_(EulerMath.modpow(2, 10, 13) == 10, "2^10 mod 13 = 10");
        assert_(EulerMath.modpow(5, 0, 7)   == 1, "5^0 mod 7 = 1");
        System.out.println();
    }

    static void testEulerVerificacion() {
        System.out.println("▸ Teorema de Euler — Verificación");
        // Casos que deben verificar
        long[][] casos = {{7,15},{3,11},{17,36},{2,9},{5,8}};
        for (long[] c : casos) {
            EulerMath.ResultadoEuler r = EulerMath.verificar(c[0], c[1]);
            if (r.gcd() == 1) {
                assert_(r.verificado(), c[0] + "^φ(" + c[1] + ") ≡ 1 (mod " + c[1] + ")");
            }
        }
        // Caso no coprimo
        EulerMath.ResultadoEuler noCoprimo = EulerMath.verificar(6, 9);
        assert_(noCoprimo.gcd() == 3, "gcd(6,9) = 3 → no coprimos, teorema no aplica");
        System.out.println();
    }

    static void testRSA() {
        System.out.println("▸ Simulador RSA");
        SimuladorRSA.ParDeClaves claves = SimuladorRSA.generarClaves(61, 53);
        long[] mensajes = {42, 1, 100, claves.publica().n() - 1};
        for (long m : mensajes) {
            try {
                long c = SimuladorRSA.cifrar(m, claves.publica());
                long d = SimuladorRSA.descifrar(c, claves.privada());
                assert_(d == m, "RSA: cifrar/descifrar " + m + " → " + d);
            } catch (IllegalArgumentException e) {
                // mensaje >= n, ignorar
            }
        }
        System.out.println();
    }

    static void testTimingComparaciones() {
        System.out.println("▸ Comparación de Tiempo Constante");
        byte[] a = {0x7F, 0x3A, 0x11, 0x44, 0x2B, 0x18, (byte)0xD0, (byte)0xE5};
        byte[] b = a.clone();
        byte[] c = {0x00, 0x3A, 0x11, 0x44, 0x2B, 0x18, (byte)0xD0, (byte)0xE5};

        assert_(EscudoTiempoConstante.comparacionSegura(a, b),  "Iguales → true");
        assert_(!EscudoTiempoConstante.comparacionSegura(a, c), "Distintas → false");
        assert_(EscudoTiempoConstante.comparacionInsegura(a, b),  "Inseguro: iguales → true");
        assert_(!EscudoTiempoConstante.comparacionInsegura(a, c), "Inseguro: distintas → false");

        // Ambas implementaciones deben dar el mismo resultado
        for (int i = 0; i < a.length; i++) {
            byte[] v = a.clone();
            v[i] = (byte)(a[i] + 1);
            assert_(
                EscudoTiempoConstante.comparacionSegura(a, v) ==
                EscudoTiempoConstante.comparacionInsegura(a, v),
                "Consistencia en byte " + i
            );
        }
        System.out.println();
    }

    static void testMemoria() {
        System.out.println("▸ Escudo de Memoria");
        // Verificar que operacionSegura no lanza excepcion
        try {
            String r = EscudoMemoria.operacionSegura(1L);
            assert_(r.contains("segura"), "operacionSegura retorna resultado válido");
        } catch (Exception e) {
            assert_(false, "operacionSegura no debe lanzar excepción: " + e.getMessage());
        }
        System.out.println();
    }

    static void assert_(boolean condicion, String descripcion) {
        if (condicion) {
            System.out.println("  \u001B[32m✓\u001B[0m " + descripcion);
            pasados++;
        } else {
            System.out.println("  \u001B[31m✗ FALLO: " + descripcion + "\u001B[0m");
            fallidos++;
        }
    }
}

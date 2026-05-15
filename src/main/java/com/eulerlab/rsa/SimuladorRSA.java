package com.eulerlab.rsa;

import com.eulerlab.core.EulerMath;

import java.math.BigInteger;
import java.util.Random;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         SIMULADOR RSA — Basado en el Teorema de Euler        ║
 * ║   Cifrado y descifrado usando la matemática de Euler         ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * RSA se basa DIRECTAMENTE en el Teorema de Euler:
 *
 *   1. Elegir dos primos p y q
 *   2. n = p × q      (módulo público)
 *   3. φ(n) = (p-1)(q-1)     (función totiente, SECRETO)
 *   4. e: coprimo con φ(n)   (exponente público)
 *   5. d = e⁻¹ mod φ(n)      (clave privada)
 *
 *   Cifrar:   C = M^e mod n
 *   Descifrar: M = C^d mod n
 *
 *   ¿Por qué funciona? Porque por el Teorema de Euler:
 *   M^(e×d) ≡ M^1 ≡ M (mod n)
 */
public final class SimuladorRSA {

    private SimuladorRSA() {}

    public record ClavePublica(long e, long n) {}
    public record ClavePrivada(long d, long n) {}
    public record ParDeClaves(ClavePublica publica, ClavePrivada privada, long phi) {}

    // ─────────────────────────────────────────────────────────────
    // 1. GENERACIÓN DE CLAVES
    // ─────────────────────────────────────────────────────────────

    /**
     * Genera un par de claves RSA con primos pequeños.
     * (Educativo: RSA real usa primos de 2048+ bits)
     *
     * @param p primer primo
     * @param q segundo primo (distinto de p)
     */
    public static ParDeClaves generarClaves(long p, long q) {
        if (!esPrimo(p) || !esPrimo(q)) {
            throw new IllegalArgumentException("p y q deben ser primos.");
        }
        if (p == q) {
            throw new IllegalArgumentException("p y q deben ser distintos.");
        }

        long n = p * q;
        long phi = (p - 1) * (q - 1);   // Totiente de n = p×q

        // Elegir e: debe ser coprimo con φ(n) y 1 < e < φ(n)
        long e = elegirE(phi);

        // d: inverso modular de e respecto a φ(n)
        // e × d ≡ 1 (mod φ(n))
        long d = inversaModular(e, phi);

        return new ParDeClaves(new ClavePublica(e, n), new ClavePrivada(d, n), phi);
    }

    // ─────────────────────────────────────────────────────────────
    // 2. CIFRADO — M^e mod n
    // ─────────────────────────────────────────────────────────────

    /**
     * Cifra un mensaje numérico M usando la clave pública.
     * C = M^e mod n
     *
     * @param mensaje  entero a cifrar (debe ser < n)
     * @param clave    clave pública {e, n}
     * @return mensaje cifrado C
     */
    public static long cifrar(long mensaje, ClavePublica clave) {
        if (mensaje >= clave.n()) {
            throw new IllegalArgumentException(
                "El mensaje (" + mensaje + ") debe ser menor que n (" + clave.n() + ")");
        }
        return EulerMath.modpow(mensaje, clave.e(), clave.n());
    }

    // ─────────────────────────────────────────────────────────────
    // 3. DESCIFRADO — C^d mod n
    // ─────────────────────────────────────────────────────────────

    /**
     * Descifra un mensaje cifrado C usando la clave privada.
     * M = C^d mod n
     *
     * ¿Por qué funciona? El Teorema de Euler garantiza:
     *   C^d = (M^e)^d = M^(e×d) = M^(1 + k×φ(n)) ≡ M (mod n)
     *
     * @param cifrado  mensaje cifrado C
     * @param clave    clave privada {d, n}
     * @return mensaje original M
     */
    public static long descifrar(long cifrado, ClavePrivada clave) {
        return EulerMath.modpow(cifrado, clave.d(), clave.n());
    }

    // ─────────────────────────────────────────────────────────────
    // 4. DEMO COMPLETO
    // ─────────────────────────────────────────────────────────────

    public static void ejecutarDemo() {
        String sep = "─".repeat(56);
        System.out.println("\n" + sep);
        System.out.println("  SIMULADOR RSA — Cifrado basado en Euler");
        System.out.println(sep);

        // Primos de ejemplo
        long p = 61, q = 53;
        long mensaje = 42; // el mensaje a cifrar

        System.out.println("\n  [SETUP] Primos elegidos:");
        System.out.println("    p = " + p + ",  q = " + q);

        ParDeClaves claves = generarClaves(p, q);

        System.out.println("\n  [CLAVES GENERADAS]");
        System.out.println("    n = p × q = " + claves.publica().n());
        System.out.println("    φ(n) = (p-1)(q-1) = " + claves.phi());
        System.out.println("    e (clave pública)  = " + claves.publica().e());
        System.out.println("    d (clave privada)  = " + claves.privada().d());
        System.out.println("    Verificación: e×d mod φ(n) = " +
            ((claves.publica().e() * claves.privada().d()) % claves.phi()));

        System.out.println("\n  [CIFRADO] M = " + mensaje);
        long cifrado = cifrar(mensaje, claves.publica());
        System.out.println("    C = " + mensaje + "^" + claves.publica().e() +
            " mod " + claves.publica().n() + " = " + cifrado);

        System.out.println("\n  [DESCIFRADO] C = " + cifrado);
        long descifrado = descifrar(cifrado, claves.privada());
        System.out.println("    M = " + cifrado + "^" + claves.privada().d() +
            " mod " + claves.privada().n() + " = " + descifrado);

        System.out.println("\n  [RESULTADO]");
        boolean exito = (descifrado == mensaje);
        System.out.println("    Original:   " + mensaje);
        System.out.println("    Descifrado: " + descifrado);
        System.out.println("    Match: " + (exito ? "✓ RSA FUNCIONA" : "✗ ERROR"));

        System.out.println("\n  [CONEXIÓN CON EULER]");
        System.out.println("    M^(e×d) mod n = M^(1 + k×φ(n)) mod n");
        System.out.println("    Por el Teorema de Euler: a^φ(n) ≡ 1 (mod n)");
        System.out.println("    Por eso M^(e×d) ≡ M (mod n)  ← ¡aquí está la magia!");
        System.out.println(sep);
    }

    // ─────────────────────────────────────────────────────────────
    // Utilidades matemáticas privadas
    // ─────────────────────────────────────────────────────────────

    private static boolean esPrimo(long n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (long i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    private static long elegirE(long phi) {
        long e = 65537; // Valor estándar en RSA real
        if (EulerMath.gcd(e, phi) == 1) return e;
        // Fallback: buscar e coprimo con phi
        for (e = 3; e < phi; e += 2) {
            if (EulerMath.gcd(e, phi) == 1) return e;
        }
        throw new ArithmeticException("No se encontró e válido");
    }

    private static long inversaModular(long e, long phi) {
        BigInteger bE = BigInteger.valueOf(e);
        BigInteger bPhi = BigInteger.valueOf(phi);
        return bE.modInverse(bPhi).longValue();
    }
}

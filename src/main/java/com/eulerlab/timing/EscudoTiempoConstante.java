package com.eulerlab.timing;

import java.util.Arrays;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║       ESCUDO DE TIEMPO CONSTANTE — Side-Channel Attack       ║
 * ║   Prevención de ataques por análisis de tiempo de ejecución  ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Problema (Timing Attack):
 *   Si comparas bytes con un if-and-return-early, el CPU se detiene
 *   en el primer byte diferente. Un atacante que mida el tiempo de
 *   respuesta puede reconstruir la firma byte a byte.
 *
 *   Ejemplo:
 *     Firma correcta:  [0x7F, 0x3A, 0x91, 0xC4, 0x2B, 0x88, 0xD0, 0xE5]
 *     Intento: byte 0 = 0x00 → falla en 1ms (1 byte evaluado)
 *     Intento: byte 0 = 0x7F → pasa, falla en byte 1 en 2ms
 *     → Con suficientes intentos el atacante reconstruye todo.
 *
 * Solución:
 *   Usar XOR bit a bit + OR acumulador: el CPU SIEMPRE evalúa
 *   los N bytes completos, sin importar dónde esté la diferencia.
 */
public final class EscudoTiempoConstante {

    private EscudoTiempoConstante() {}

    // ─────────────────────────────────────────────────────────────
    // ❌ ANTIPATRÓN — Comparación con early return (insegura)
    // ─────────────────────────────────────────────────────────────

    /**
     * INCORRECTO: retorna false inmediatamente al primer byte distinto.
     * Un atacante puede medir el tiempo y saber en qué posición falló.
     *
     * Vulnerabilidad: O(k) donde k = índice del primer byte diferente.
     */
    public static boolean comparacionInsegura(byte[] firmaCalculada, byte[] firmaRecibida) {
        if (firmaCalculada.length != firmaRecibida.length) return false;

        for (int i = 0; i < firmaCalculada.length; i++) {
            if (firmaCalculada[i] != firmaRecibida[i]) {
                return false; // ← CPU SE DETIENE AQUÍ. Fuga de tiempo.
            }
        }
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    // ✅ SOLUCIÓN — Comparación de Tiempo Constante (XOR + OR)
    // ─────────────────────────────────────────────────────────────

    /**
     * CORRECTO: Tiempo constante O(n) siempre, sin importar diferencias.
     *
     * Lógica de compuertas:
     *   XOR (^): da 0x00 si dos bytes son IGUALES, distinto de 0 si difieren.
     *   OR  (|): acumula cualquier diferencia encontrada.
     *
     * Si al final acumulador == 0, todos los XOR dieron 0 → son iguales.
     * Si acumulador != 0, hubo al menos una diferencia.
     *
     * El CPU siempre evalúa los N bytes. No hay información de tiempo.
     */
    public static boolean comparacionSegura(byte[] firmaCalculada, byte[] firmaRecibida) {
        if (firmaCalculada.length != firmaRecibida.length) return false;

        int acumulador = 0;
        for (int i = 0; i < firmaCalculada.length; i++) {
            // Sin ningún 'if' dentro del bucle.
            // XOR da 0 solo cuando los bytes son idénticos.
            acumulador |= (firmaCalculada[i] ^ firmaRecibida[i]);
        }

        return acumulador == 0; // 0 = todas las diferencias XOR fueron 0 = iguales
    }

    // ─────────────────────────────────────────────────────────────
    // Benchmark real de tiempo de ejecución
    // ─────────────────────────────────────────────────────────────

    private static final int ITERACIONES_BENCHMARK = 100_000;

    /**
     * Mide el tiempo real de ambas implementaciones y muestra
     * cómo el early-return filtra información de timing.
     */
    public static ResultadoBenchmark benchmark(byte[] firmaReal, byte[] intento) {
        // Warm-up JVM
        for (int i = 0; i < 1000; i++) {
            comparacionInsegura(firmaReal, intento);
            comparacionSegura(firmaReal, intento);
        }

        // Medir inseguro
        long t0 = System.nanoTime();
        boolean ri = false;
        for (int i = 0; i < ITERACIONES_BENCHMARK; i++) ri = comparacionInsegura(firmaReal, intento);
        long tiempoInseguro = (System.nanoTime() - t0) / ITERACIONES_BENCHMARK;

        // Medir seguro
        t0 = System.nanoTime();
        boolean rs = false;
        for (int i = 0; i < ITERACIONES_BENCHMARK; i++) rs = comparacionSegura(firmaReal, intento);
        long tiempoSeguro = (System.nanoTime() - t0) / ITERACIONES_BENCHMARK;

        return new ResultadoBenchmark(tiempoInseguro, tiempoSeguro, ri, rs);
    }

    public record ResultadoBenchmark(
        long nsInseguro,
        long nsSeguro,
        boolean resultadoInseguro,
        boolean resultadoSeguro
    ) {}

    // ─────────────────────────────────────────────────────────────
    // Demo comparativa de 3 escenarios de ataque
    // ─────────────────────────────────────────────────────────────

    public static void ejecutarDemo() {
        String sep = "─".repeat(56);
        System.out.println("\n" + sep);
        System.out.println("  ESCUDO DE TIEMPO CONSTANTE — Simulación de ataque");
        System.out.println(sep);

        // Firma real (generada por el proceso criptográfico)
        byte[] firmaReal = {0x7F, 0x3A, 0x11, 0x44, 0x2B, 0x18, (byte)0xD0, (byte)0xE5};

        System.out.println("\n  Firma original: " + bytesToHex(firmaReal));
        System.out.println("  Longitud: " + firmaReal.length + " bytes\n");

        // Escenario 1: Fallo en byte 0 (muy temprano)
        byte[] intentoTemprano = Arrays.copyOf(firmaReal, firmaReal.length);
        intentoTemprano[0] = 0x00;
        escenario("Escenario 1 — Fallo en byte 0 (fuga rápida)", firmaReal, intentoTemprano);

        // Escenario 2: Fallo en byte 6 (casi al final)
        byte[] intentoTardio = Arrays.copyOf(firmaReal, firmaReal.length);
        intentoTardio[6] = 0x00;
        escenario("Escenario 2 — Fallo en byte 6 (fuga tardía)", firmaReal, intentoTardio);

        // Escenario 3: Firmas idénticas
        byte[] intentoCorrecto = Arrays.copyOf(firmaReal, firmaReal.length);
        escenario("Escenario 3 — Firmas idénticas (sin fuga)", firmaReal, intentoCorrecto);

        System.out.println(sep);
        System.out.println("  CONCLUSIÓN:");
        System.out.println("  El código seguro siempre tarda ≈ el mismo tiempo.");
        System.out.println("  El código inseguro varía según el byte de fallo.");
        System.out.println("  Esa variación es la información que roba el hacker.");
        System.out.println(sep);
    }

    private static void escenario(String titulo, byte[] real, byte[] intento) {
        System.out.println("  ┌─ " + titulo);
        System.out.println("  │  Intento: " + bytesToHex(intento));

        ResultadoBenchmark bench = benchmark(real, intento);

        System.out.printf("  │  Inseguro: %4d ns  →  resultado: %s%n",
            bench.nsInseguro(), bench.resultadoInseguro() ? "✓" : "✗");
        System.out.printf("  │  Seguro:   %4d ns  →  resultado: %s%n",
            bench.nsSeguro(), bench.resultadoSeguro() ? "✓" : "✗");

        long diff = Math.abs(bench.nsInseguro() - bench.nsSeguro());
        System.out.printf("  └─ Diferencia de tiempo: %d ns%n%n", diff);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("0x%02X", bytes[i]));
            if (i < bytes.length - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }
}

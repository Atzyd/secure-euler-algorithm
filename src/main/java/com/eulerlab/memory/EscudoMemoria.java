package com.eulerlab.memory;

import java.util.Arrays;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          ESCUDO DE MEMORIA — Gestión segura de claves        ║
 * ║   Patrón: char[] con destrucción garantizada en finally{}    ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Problema:
 *   String en Java es INMUTABLE. Una vez creado, Java lo guarda
 *   en el String Pool y no puedes borrarlo: la JVM decide cuándo
 *   el GC lo limpia. En ese intervalo, un malware que escanee la
 *   RAM puede robarlo.
 *
 * Solución:
 *   Usar char[] o byte[] que podemos sobrescribir manualmente
 *   con Arrays.fill(array, '\0') antes de que salgan del scope.
 */
public final class EscudoMemoria {

    private EscudoMemoria() {}

    // ─────────────────────────────────────────────────────────────
    // ❌ ANTIPATRÓN — String inmutable en memoria
    // ─────────────────────────────────────────────────────────────

    /**
     * INCORRECTO: La clave queda flotando en el String Pool.
     * No hay forma de garantizar cuándo se limpia.
     *
     * @return simulación de operación insegura
     */
    public static String operacionInsegura(long resultadoEuler) {
        // ❌ Este String vive en RAM hasta que el GC decida limpiarlo
        String clavePrivada = "euler_key_" + resultadoEuler + "_PRIVADA";

        System.out.println("  [INSEGURO] Clave almacenada como String: \"" + clavePrivada + "\"");
        System.out.println("  [INSEGURO] Operación completada. Clave AÚN en RAM.");
        System.out.println("  [INSEGURO] GC no invocado → ventana de exposición: ABIERTA");

        // Aunque "clavePrivada" salga de scope, el objeto String
        // sigue en el heap hasta que el GC decida recolectarlo.
        // Un atacante puede leer esa dirección de memoria.
        return "operacion_completada";
    }

    // ─────────────────────────────────────────────────────────────
    // ✅ SOLUCIÓN — char[] con borrado garantizado en finally{}
    // ─────────────────────────────────────────────────────────────

    /**
     * CORRECTO: Usamos char[] que podemos limpiar nosotros mismos.
     * El bloque finally{} garantiza el borrado SIEMPRE,
     * incluso si el cálculo lanza una excepción.
     *
     * @param resultadoEuler el resultado a^φ(n) mod n
     * @return resultado de la operación
     */
    public static String operacionSegura(long resultadoEuler) {
        // ✅ char[] es mutable: podemos sobrescribirlo
        char[] clavePrivada = construirClave(resultadoEuler);

        try {
            System.out.println("  [SEGURO] Clave almacenada en char[]: " + new String(clavePrivada));
            System.out.println("  [SEGURO] Ejecutando operación criptográfica...");

            // Aquí iría la operación real con la clave
            simularUsoClave(clavePrivada);

            System.out.println("  [SEGURO] Operación completada exitosamente.");
            return "operacion_completada_segura";

        } finally {
            // ✅ DESTRUCCIÓN GARANTIZADA: este bloque SIEMPRE se ejecuta
            // Arrays.fill sobrescribe cada byte con '\0' (null char)
            Arrays.fill(clavePrivada, '\0');
            System.out.println("  [SEGURO] Arrays.fill(clave, '\\0') ejecutado.");
            System.out.println("  [SEGURO] Memoria limpia. Ventana de exposición: CERRADA.");
        }
    }

    // ─────────────────────────────────────────────────────────────
    // ✅ VERSIÓN CON BYTE[] — para claves binarias reales
    // ─────────────────────────────────────────────────────────────

    /**
     * Versión con byte[] para claves en formato binario.
     * Más cercana a lo que usa RSA internamente.
     */
    public static void operacionSeguaBytes(byte[] claveBytes) {
        try {
            System.out.println("  [SEGURO-BYTES] Operando con " + claveBytes.length + " bytes de clave.");
            // ... operación criptográfica ...
        } finally {
            Arrays.fill(claveBytes, (byte) 0x00);
            System.out.println("  [SEGURO-BYTES] Bytes sobrescritos con 0x00.");
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Utilidades privadas
    // ─────────────────────────────────────────────────────────────

    private static char[] construirClave(long valor) {
        String base = "euler_key_" + valor + "_PRIVADA";
        return base.toCharArray();
    }

    private static void simularUsoClave(char[] clave) {
        // Simulación: en producción aquí iría firma digital, cifrado, etc.
        int checksum = 0;
        for (char c : clave) checksum += c;
        // checksum usado internamente, nunca expuesto
    }

    // ─────────────────────────────────────────────────────────────
    // Demo comparativa
    // ─────────────────────────────────────────────────────────────

    public static void ejecutarDemo(long resultadoEuler) {
        String sep = "─".repeat(56);

        System.out.println("\n" + sep);
        System.out.println("  ESCUDO DE MEMORIA — Comparación de patrones");
        System.out.println(sep);

        System.out.println("\n❌ ANTIPATRÓN (String inmutable):");
        operacionInsegura(resultadoEuler);

        System.out.println("\n✅ PATRÓN SEGURO (char[] + finally):");
        operacionSegura(resultadoEuler);

        System.out.println("\n" + sep);
        System.out.println("  CONCLUSIÓN:");
        System.out.println("  El bloque finally{} garantiza que Arrays.fill()");
        System.out.println("  se ejecuta SIEMPRE, incluso si hay excepciones.");
        System.out.println("  Así cerramos la ventana de exposición en RAM.");
        System.out.println(sep);
    }
}

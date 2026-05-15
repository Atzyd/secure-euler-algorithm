import java.math.BigInteger;
import java.security.SecureRandom;

public class MotorMatematicoEuler {
    
    // Genera llaves reales O(1) usando la Función Totiente
    public static void generarLlavesSeguras() {
        int bitLength = 2048; // Estándar actual de seguridad militar/bancaria
        SecureRandom random = new SecureRandom();

        System.out.println(" -> Generando números primos gigantes (p y q)...");
        BigInteger p = BigInteger.probablePrime(bitLength / 2, random);
        BigInteger q = BigInteger.probablePrime(bitLength / 2, random);

        BigInteger n = p.multiply(q);

        // Teorema de Euler: phi(n) = (p-1)*(q-1)
        BigInteger pMinus1 = p.subtract(BigInteger.ONE);
        BigInteger qMinus1 = q.subtract(BigInteger.ONE);
        BigInteger phi_n = pMinus1.multiply(qMinus1);

        BigInteger e = BigInteger.valueOf(65537); // Exponente público estándar
        BigInteger d = e.modInverse(phi_n);       // Llave privada

        System.out.println(" -> ¡Llaves generadas con éxito usando el Teorema de Euler!");
        System.out.println(" -> Tamaño del Módulo (n): " + n.bitLength() + " bits.");
    }
}

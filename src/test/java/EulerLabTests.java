import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class EulerLabTests {

    @Test
    public void pruebaComparacionSegura_FirmasIguales_RetornaTrue() {
        byte[] firmaA = {0x01, 0x0A, 0x0F};
        byte[] firmaB = {0x01, 0x0A, 0x0F};
        
        boolean resultado = EscudoTiempoConstante.compararSeguro(firmaA, firmaB);
        Assertions.assertTrue(resultado, "El algoritmo debe aceptar firmas idénticas");
    }

    @Test
    public void pruebaComparacionSegura_FirmasDiferentes_RetornaFalse() {
        byte[] firmaA = {0x01, 0x0A, 0x0F};
        byte[] firmaB = {0x01, 0x0A, 0x00}; 
        
        boolean resultado = EscudoTiempoConstante.compararSeguro(firmaA, firmaB);
        Assertions.assertFalse(resultado, "El algoritmo debe rechazar firmas con diferencias");
    }
}

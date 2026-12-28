package dio.spring.speech.infrastructure.ai;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.*;

class NarradorSaldoTest {
    @Test
    void entregaAoSintetizadorAFraseDaDividaEDevolveOMp3() {
        var sintetizador = mock(SintetizadorVoz.class);
        var narrador = new NarradorSaldo(sintetizador);
        var frase = "Você está devendo um real e um centavo.";
        byte[] mp3 = {1, 2, 3};
        when(sintetizador.sintetizar(frase)).thenReturn(mp3);

        assertArrayEquals(mp3, narrador.narrar(new BigDecimal("-1.01")));

        verify(sintetizador).sintetizar(frase);
    }
}

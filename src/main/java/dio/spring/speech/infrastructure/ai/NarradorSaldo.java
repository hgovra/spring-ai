package dio.spring.speech.infrastructure.ai;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class NarradorSaldo {
    private final SintetizadorVoz sintetizador;

    public NarradorSaldo(SintetizadorVoz sintetizador) {
        this.sintetizador = sintetizador;
    }

    public byte[] narrar(BigDecimal saldo) {
        return sintetizador.sintetizar(FraseSaldo.criar(saldo));
    }
}

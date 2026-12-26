package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.ConsultarSaldoUseCase;
import dio.spring.speech.infrastructure.ai.NarradorSaldo;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaldoController {
    private final ConsultarSaldoUseCase consultarSaldo;
    private final NarradorSaldo narrador;

    public SaldoController(ConsultarSaldoUseCase consultarSaldo, NarradorSaldo narrador) {
        this.consultarSaldo = consultarSaldo;
        this.narrador = narrador;
    }

    @GetMapping(value = "/saldo", produces = "audio/mpeg")
    public ResponseEntity<byte[]> consultar() {
        var saldo = consultarSaldo.executar();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("Content-Disposition", "inline; filename=\"saldo.mp3\"")
                .body(narrador.narrar(saldo));
    }
}

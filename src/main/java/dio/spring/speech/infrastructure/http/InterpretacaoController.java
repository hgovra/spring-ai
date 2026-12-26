package dio.spring.speech.infrastructure.http;

import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.OperacaoInterpretada;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("diagnostico")
@RestController
@RequestMapping("/interpretacoes")
public class InterpretacaoController {

    private final InterpretadorOperacao interpretador;

    public InterpretacaoController(
            InterpretadorOperacao interpretador
    ) {
        this.interpretador = interpretador;
    }

    @PostMapping(
            consumes = MediaType.TEXT_PLAIN_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public OperacaoInterpretada interpretar(
            @RequestBody String texto
    ) {
        if (texto.isBlank()) {
            throw new RegraDeNegocioException(
                    "O texto não pode estar vazio."
            );
        }

        return interpretador.interpretar(texto);
    }
}
package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.PersistirOperacaoUseCase;
import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import dio.spring.speech.infrastructure.http.response.OperacaoResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@RestController
@RequestMapping("/operacoes")
public class OperacaoController {
    private final PersistirOperacaoUseCase persistirOperacaoUseCase;

    public OperacaoController(PersistirOperacaoUseCase persistirOperacaoUseCase) {
        this.persistirOperacaoUseCase = persistirOperacaoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntityModel<OperacaoResponse> criar(@Valid @RequestBody OperacaoRequest requisicao) {
        var input = new PersistirOperacaoInput(
                requisicao.tipo(),
                requisicao.tipo().categoriaPorNome(requisicao.categoria()),
                requisicao.descricao(),
                requisicao.valor()
        );

        Operacao operacao = persistirOperacaoUseCase.executar(input);

        return EntityModel.of(
                OperacaoResponse.de(operacao),
                linkTo(OperacaoController.class).slash(operacao.getId()).withSelfRel(),
                linkTo(OperacaoController.class).withRel("operacoes")
        );
    }
}
package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.ListarOperacoesUseCase;
import dio.spring.speech.application.ObterOperacaoPorIdUseCase;
import dio.spring.speech.application.PersistirOperacaoUseCase;
import dio.spring.speech.application.input.ListarOperacoesInput;
import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import dio.spring.speech.infrastructure.http.response.OperacaoResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/operacoes")
public class OperacaoController {
    private final PersistirOperacaoUseCase persistirOperacaoUseCase;
    private final ListarOperacoesUseCase listarOperacoesUseCase;
    private final ObterOperacaoPorIdUseCase obterOperacaoPorIdUseCase;
    private final PreparadorOperacaoPorAudio preparador;

    public OperacaoController(
            PersistirOperacaoUseCase persistirOperacaoUseCase,
            ListarOperacoesUseCase listarOperacoesUseCase,
            ObterOperacaoPorIdUseCase obterOperacaoPorIdUseCase,
            PreparadorOperacaoPorAudio preparador
    ) {
        this.persistirOperacaoUseCase = persistirOperacaoUseCase;
        this.listarOperacoesUseCase = listarOperacoesUseCase;
        this.obterOperacaoPorIdUseCase = obterOperacaoPorIdUseCase;
        this.preparador = preparador;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntityModel<OperacaoResponse> criar(@Valid @RequestBody OperacaoRequest requisicao) {
        return persistir(requisicao);
    }

    @PostMapping(
            value = "/audio",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public EntityModel<OperacaoResponse> criarPorAudio(
            @RequestParam("arquivo") MultipartFile arquivo
    ) {
        if (arquivo.isEmpty()) {
            throw new RegraDeNegocioException(
                    "O arquivo de áudio está vazio."
            );
        }

        var requisicao = preparador.preparar(arquivo.getResource());

        return persistir(requisicao);
    }

    @GetMapping("/{id}")
    public EntityModel<OperacaoResponse> obterPorId(@PathVariable UUID id) {
        var output = obterOperacaoPorIdUseCase.executar(id);
        return gerarLinks(output);
    }

    @GetMapping
    public CollectionModel<EntityModel<OperacaoResponse>> listar(
            @RequestParam(required = false) Tipo tipo,
            @RequestParam(required = false) String categoria
    ) {
        var input = new ListarOperacoesInput(tipo, categoria);

        var modelos = listarOperacoesUseCase.executar(input).stream()
                .map(this::gerarLinks)
                .toList();

        return CollectionModel.of(
                modelos,
                linkTo(
                        methodOn(OperacaoController.class)
                                .listar(tipo, categoria)
                ).withSelfRel()
        );
    }

    private EntityModel<OperacaoResponse> gerarLinks(OperacaoOutput output) {
        return EntityModel.of(
                OperacaoResponse.de(output),
                linkTo(OperacaoController.class).slash(output.id()).withSelfRel(),
                linkTo(OperacaoController.class).withRel("operacoes")
        );
    }

    private EntityModel<OperacaoResponse> persistir(
            OperacaoRequest requisicao
    ) {
        var input = new PersistirOperacaoInput(
                requisicao.tipo(),
                requisicao.tipo().categoriaPorNome(requisicao.categoria()),
                requisicao.descricao(),
                requisicao.valor()
        );

        return gerarLinks(persistirOperacaoUseCase.executar(input));
    }
}

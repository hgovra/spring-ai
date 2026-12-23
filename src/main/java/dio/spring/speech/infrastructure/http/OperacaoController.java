package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.*;
import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import dio.spring.speech.infrastructure.ai.ValidadorOperacaoInterpretada;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import dio.spring.speech.infrastructure.http.response.OperacaoResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/operacoes")
public class OperacaoController {
    private final PersistirOperacaoUseCase persistirOperacaoUseCase;
    private final ListarOperacoesUseCase listarOperacoesUseCase;
    private final ListarOperacoesPorTipoUseCase listarOperacoesPorTipoUseCase;
    private final ListarOperacoesPorCategoriaUseCase listarOperacoesPorCategoriaUseCase;
    private final ObterOperacaoPorIdUseCase obterOperacaoPorIdUseCase;
    private final TranscritorAudio transcritor;
    private final InterpretadorOperacao interpretador;
    private final ValidadorOperacaoInterpretada validador;

    public OperacaoController(
            PersistirOperacaoUseCase persistirOperacaoUseCase,
            ListarOperacoesUseCase listarOperacoesUseCase,
            ListarOperacoesPorTipoUseCase listarOperacoesPorTipoUseCase,
            ListarOperacoesPorCategoriaUseCase listarOperacoesPorCategoriaUseCase,
            ObterOperacaoPorIdUseCase obterOperacaoPorIdUseCase,
            TranscritorAudio transcritor,
            InterpretadorOperacao interpretador,
            ValidadorOperacaoInterpretada validador
    ) {
        this.persistirOperacaoUseCase = persistirOperacaoUseCase;
        this.listarOperacoesUseCase = listarOperacoesUseCase;
        this.listarOperacoesPorTipoUseCase = listarOperacoesPorTipoUseCase;
        this.listarOperacoesPorCategoriaUseCase =
                listarOperacoesPorCategoriaUseCase;
        this.obterOperacaoPorIdUseCase = obterOperacaoPorIdUseCase;
        this.transcritor = transcritor;
        this.interpretador = interpretador;
        this.validador = validador;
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

        String texto = transcritor.transcrever(arquivo.getResource());

        if (texto == null || texto.isBlank()) {
            throw new RegraDeNegocioException(
                    "Não foi possível identificar uma fala no áudio."
            );
        }

        var operacao = interpretador.interpretar(texto);

        var requisicao = validador.validar(operacao);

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
            @RequestParam(required = false) String categoria) {

        List<OperacaoOutput> outputs;

        if (categoria != null) {
            Categoria cat = Categoria.porNome(categoria);
            if (tipo != null && !tipo.eDoTipo(cat)) {
                throw new RegraDeNegocioException(categoria + " não é categoria válida para " + tipo);
            }
            outputs = listarOperacoesPorCategoriaUseCase.executar(cat);
        } else if (tipo != null) {
            outputs = listarOperacoesPorTipoUseCase.executar(tipo);
        } else {
            outputs = listarOperacoesUseCase.executar();
        }

        List<EntityModel<OperacaoResponse>> modelos = outputs.stream()
                .map(this::gerarLinks)
                .toList();

        return CollectionModel.of(
                modelos,
                linkTo(methodOn(OperacaoController.class).listar(tipo, categoria)).withSelfRel()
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

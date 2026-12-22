package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.ListarOperacoesPorCategoriaUseCase;
import dio.spring.speech.application.ListarOperacoesPorTipoUseCase;
import dio.spring.speech.application.ListarOperacoesUseCase;
import dio.spring.speech.application.PersistirOperacaoUseCase;
import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import dio.spring.speech.infrastructure.http.response.OperacaoResponse;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/operacoes")
public class OperacaoController {
    private final PersistirOperacaoUseCase persistirOperacaoUseCase;
    private final ListarOperacoesUseCase listarOperacoesUseCase;
    private final ListarOperacoesPorTipoUseCase listarOperacoesPorTipoUseCase;
    private final ListarOperacoesPorCategoriaUseCase listarOperacoesPorCategoriaUseCase;

    public OperacaoController(PersistirOperacaoUseCase persistirOperacaoUseCase,
                              ListarOperacoesUseCase listarOperacoesUseCase,
                              ListarOperacoesPorTipoUseCase listarOperacoesPorTipoUseCase,
                              ListarOperacoesPorCategoriaUseCase listarOperacoesPorCategoriaUseCase) {
        this.persistirOperacaoUseCase = persistirOperacaoUseCase;
        this.listarOperacoesUseCase = listarOperacoesUseCase;
        this.listarOperacoesPorTipoUseCase = listarOperacoesPorTipoUseCase;
        this.listarOperacoesPorCategoriaUseCase = listarOperacoesPorCategoriaUseCase;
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

        return gerarLinks(persistirOperacaoUseCase.executar(input));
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
}

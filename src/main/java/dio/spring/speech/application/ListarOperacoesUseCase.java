package dio.spring.speech.application;

import dio.spring.speech.application.input.ListarOperacoesInput;
import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.OperacaoRepository;
import dio.spring.speech.domain.RegraDeNegocioException;

import java.util.List;

public class ListarOperacoesUseCase {

    private final OperacaoRepository repository;

    public ListarOperacoesUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public List<OperacaoOutput> executar(ListarOperacoesInput input) {
        return pesquisar(input).stream()
                .map(OperacaoOutput::de)
                .toList();
    }

    private List<Operacao> pesquisar(ListarOperacoesInput input) {
        var tipo = input.tipo();

        if (input.categoria() != null) {
            var categoria = Categoria.porNome(input.categoria());

            if (tipo != null && !tipo.eDoTipo(categoria)) {
                throw new RegraDeNegocioException(
                        input.categoria()
                                + " não é categoria válida para "
                                + tipo
                );
            }

            return repository.findAllByCategoria(categoria);
        }

        if (tipo != null) {
            return repository.findAllByTipo(tipo);
        }

        return repository.findAll();
    }
}
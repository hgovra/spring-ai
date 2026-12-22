package dio.spring.speech.application;

import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.OperacaoRepository;

import java.util.List;

public class ListarOperacoesPorCategoriaUseCase {
    private final OperacaoRepository repository;

    public ListarOperacoesPorCategoriaUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public List<OperacaoOutput> executar(Categoria categoria) {
        return repository.findAllByCategoria(categoria).stream()
                .map(OperacaoOutput::de)
                .toList();
    }
}

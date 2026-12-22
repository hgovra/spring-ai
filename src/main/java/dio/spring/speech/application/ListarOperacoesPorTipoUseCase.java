package dio.spring.speech.application;

import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.OperacaoRepository;
import dio.spring.speech.domain.Tipo;

import java.util.List;

public class ListarOperacoesPorTipoUseCase {
    private final OperacaoRepository repository;

    public ListarOperacoesPorTipoUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public List<OperacaoOutput> executar(Tipo tipo) {
        return repository.findAllByTipo(tipo).stream()
                .map(OperacaoOutput::de)
                .toList();
    }
}

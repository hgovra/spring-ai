package dio.spring.speech.application;

import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.OperacaoRepository;

import java.util.List;

public class ListarOperacoesUseCase {
    private final OperacaoRepository repository;

    public ListarOperacoesUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public List<OperacaoOutput> executar() {
        return repository.findAll().stream()
                .map(OperacaoOutput::de)
                .toList();
    }
}

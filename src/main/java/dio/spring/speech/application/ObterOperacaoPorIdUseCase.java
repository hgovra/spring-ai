package dio.spring.speech.application;

import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.OperacaoNaoEncontradaException;
import dio.spring.speech.domain.OperacaoRepository;

import java.util.UUID;

public class ObterOperacaoPorIdUseCase {
    private final OperacaoRepository repository;

    public ObterOperacaoPorIdUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public OperacaoOutput executar(UUID id) {
        return repository.findById(id)
                .map(OperacaoOutput::de)
                .orElseThrow(() -> new OperacaoNaoEncontradaException(id));
    }
}

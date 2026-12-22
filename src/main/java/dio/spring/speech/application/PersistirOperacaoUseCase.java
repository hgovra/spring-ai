package dio.spring.speech.application;

import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.application.output.OperacaoOutput;
import dio.spring.speech.domain.OperacaoRepository;

import static dio.spring.speech.domain.Operacao.criar;

public class PersistirOperacaoUseCase {
    private final OperacaoRepository repository;

    public PersistirOperacaoUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public OperacaoOutput executar(PersistirOperacaoInput input) {
        var operacao = criar(input.tipo(), input.categoria(), input.descricao(), input.valor());
        return OperacaoOutput.de(repository.save(operacao));
    }
}

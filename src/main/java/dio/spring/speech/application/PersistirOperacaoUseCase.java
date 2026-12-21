package dio.spring.speech.application;

import dio.spring.speech.application.input.PersistirOperacaoInput;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.OperacaoRepository;

import static dio.spring.speech.domain.Operacao.criar;

public class PersistirOperacaoUseCase {
    private final OperacaoRepository operacaoRepository;

    public PersistirOperacaoUseCase(OperacaoRepository operacaoRepository) {
        this.operacaoRepository = operacaoRepository;
    }

    public Operacao executar(PersistirOperacaoInput input) {
        var operacao = criar(input.tipo(), input.categoria(), input.descricao(), input.valor());
        return operacaoRepository.save(operacao);
    }
}

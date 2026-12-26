package dio.spring.speech.application;

import dio.spring.speech.domain.OperacaoRepository;

import java.math.BigDecimal;

public class ConsultarSaldoUseCase {
    private final OperacaoRepository repository;

    public ConsultarSaldoUseCase(OperacaoRepository repository) {
        this.repository = repository;
    }

    public BigDecimal executar() {
        var saldo = new BigDecimal("0.00");
        for (var operacao : repository.findAll()) {
            saldo = switch (operacao.getTipo()) {
                case ENTRADA -> saldo.add(operacao.getValor());
                case SAIDA -> saldo.subtract(operacao.getValor());
            };
        }
        return saldo;
    }
}

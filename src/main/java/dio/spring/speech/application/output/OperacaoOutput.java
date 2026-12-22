package dio.spring.speech.application.output;

import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.Tipo;

import java.math.BigDecimal;
import java.util.UUID;


public record OperacaoOutput(
        UUID id,
        Tipo tipo,
        String categoria,
        String descricao,
        BigDecimal valor
) {
    public static OperacaoOutput de(Operacao operacao) {
        return new OperacaoOutput(
                operacao.getId(),
                operacao.getTipo(),
                operacao.getCategoria().name(),
                operacao.getDescricao(),
                operacao.getValor()
        );
    }
}
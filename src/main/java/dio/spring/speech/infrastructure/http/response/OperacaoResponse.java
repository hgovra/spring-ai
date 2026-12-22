package dio.spring.speech.infrastructure.http.response;

import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.Tipo;

import java.math.BigDecimal;
import java.util.UUID;

public record OperacaoResponse(
        UUID id,
        Tipo tipo,
        String categoria,
        String descricao,
        BigDecimal valor
) {
    public static OperacaoResponse de(Operacao operacao) {
        return new OperacaoResponse(
                operacao.getId(),
                operacao.getTipo(),
                operacao.getCategoria().name(),
                operacao.getDescricao(),
                operacao.getValor()
        );
    }
}

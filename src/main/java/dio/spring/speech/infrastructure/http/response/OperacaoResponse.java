package dio.spring.speech.infrastructure.http.response;

import dio.spring.speech.application.output.OperacaoOutput;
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
    public static OperacaoResponse de(OperacaoOutput output) {
        return new OperacaoResponse(
                output.id(),
                output.tipo(),
                output.categoria(),
                output.descricao(),
                output.valor()
        );
    }
}

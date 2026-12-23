package dio.spring.speech.infrastructure.ai;

import dio.spring.speech.domain.Tipo;

import java.math.BigDecimal;

public record OperacaoInterpretada(
        Tipo tipo,
        String categoria,
        String descricao,
        BigDecimal valor
) {

    public OperacaoInterpretada {
        if (tipo == Tipo.SAIDA
                && (categoria == null || categoria.isBlank())) {
            categoria = "OUTROS";
        }
    }
}
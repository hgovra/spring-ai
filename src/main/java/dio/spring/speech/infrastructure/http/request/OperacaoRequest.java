package dio.spring.speech.infrastructure.http.request;

import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Tipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OperacaoRequest(
        @NotNull Tipo tipo,
        @NotBlank String categoria,
        String descricao,
        @NotNull @Positive BigDecimal valor
) {

}

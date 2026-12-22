package dio.spring.speech.infrastructure.http.request;

import dio.spring.speech.domain.Tipo;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record OperacaoRequest(
        @NotNull Tipo tipo,
        @NotBlank String categoria,
        @Size(max = 255) String descricao,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal valor
) {

}

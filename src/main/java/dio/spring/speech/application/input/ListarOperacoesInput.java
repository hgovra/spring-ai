package dio.spring.speech.application.input;

import dio.spring.speech.domain.Tipo;

public record ListarOperacoesInput(
        Tipo tipo,
        String categoria
) {
}
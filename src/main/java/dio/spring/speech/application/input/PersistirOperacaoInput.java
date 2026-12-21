package dio.spring.speech.application.input;

import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Tipo;

import java.math.BigDecimal;

public record PersistirOperacaoInput(Tipo tipo, Categoria categoria, String descricao, BigDecimal valor) {
}

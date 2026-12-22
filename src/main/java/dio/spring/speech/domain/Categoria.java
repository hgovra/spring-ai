package dio.spring.speech.domain;

import java.util.Arrays;
import java.util.stream.Stream;

enum Saida implements Categoria {
    ALIMENTACAO,
    TRANSPORTE,
    LAZER,
    SAUDE,
    EDUCACAO,
    OUTROS;
}

enum Entrada implements Categoria {
    SALARIO,
    TESOURO_DIRETO,
    RENDA_FIXA,
    RENDA_VARIAVEL;
}

public sealed interface Categoria {
    String name();

    static Categoria porNome(String nome) {
        return Stream.of(Saida.values(), Entrada.values())
                .flatMap(Arrays::stream)
                .filter(categoria -> categoria.name().equals(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Categoria inexistente: " + nome));
    }
}

package dio.spring.speech.domain;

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
}

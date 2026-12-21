package dio.spring.speech.domain;

public enum Tipo {
    SAIDA(Saida.class),
    ENTRADA(Entrada.class);

    private final Class<? extends Categoria> tipo;

    Tipo(Class<? extends Categoria> tipo) {
        this.tipo = tipo;
    }

    public boolean eDoTipo(Categoria categoria) {
        return tipo.isInstance(categoria);
    }
}

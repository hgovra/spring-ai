package dio.spring.speech.domain;

import java.util.Arrays;
import java.util.List;

public enum Tipo {
    SAIDA(Saida.class),
    ENTRADA(Entrada.class);

    private final Class<? extends Categoria> classeCategoria;

    Tipo(Class<? extends Categoria> classeCategoria) {
        this.classeCategoria = classeCategoria;
    }

    public boolean eDoTipo(Categoria categoria) {
        return classeCategoria.isInstance(categoria);
    }

    public Categoria categoriaPorNome(String nome) {
        return Arrays.stream(classeCategoria.getEnumConstants())
                .filter(c -> c.name().equals(nome))
                .findFirst()
                .orElseThrow(() -> new RegraDeNegocioException(
                        nome + " não é categoria de " + this));
    }

    public List<String> nomesDasCategorias() {
        return Arrays.stream(classeCategoria.getEnumConstants())
                .map(Categoria::name)
                .toList();
    }
}

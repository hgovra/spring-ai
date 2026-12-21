package dio.spring.speech.domain;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;

@Getter
public class Operacao {
    private final UUID id;
    private final Tipo tipo;
    private final Categoria categoria;
    private final String descricao;
    private final BigDecimal valor;

    private Operacao(UUID id, Tipo tipo, Categoria categoria, String descricao, BigDecimal valor) {
        this.id = Objects.requireNonNull(id, "id é obrigatório");
        this.tipo = Objects.requireNonNull(tipo, "tipo é obrigatório");
        this.categoria = Objects.requireNonNull(categoria, "categoria é obrigatória");
        this.descricao = descricao;
        this.valor = Objects.requireNonNull(valor, "valor é obrigatório")
                .setScale(2, RoundingMode.HALF_EVEN);

        if (!tipo.eDoTipo(categoria)) {
            throw new IllegalArgumentException(
                    "Categoria " + categoria.name() + " não pertence ao tipo " + tipo);
        }
        if (this.valor.signum() <= 0) {
            throw new IllegalArgumentException("valor deve ser maior que zero");
        }
    }

    public static Operacao criar(Tipo tipo, Categoria categoria, String descricao, BigDecimal valor) {
        return new Operacao(UUID.randomUUID(), tipo, categoria, descricao, valor);
    }

    public static Operacao reconstituir(UUID id, Tipo tipo, Categoria categoria, String descricao, BigDecimal valor) {
        return new Operacao(id, tipo, categoria, descricao, valor);
    }
}
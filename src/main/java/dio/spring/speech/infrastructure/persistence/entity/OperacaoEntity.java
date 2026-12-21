package dio.spring.speech.infrastructure.persistence.entity;

import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.Tipo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "operacao")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OperacaoEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false, length = 30)
    private String categoria;

    private String descricao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    public static OperacaoEntity deDominio(Operacao operacao) {
        return new OperacaoEntity(
                operacao.getId(),
                operacao.getTipo(),
                operacao.getCategoria().name(),
                operacao.getDescricao(),
                operacao.getValor()
        );
    }

    public static Operacao paraDominio(OperacaoEntity entidade) {
        return Operacao.reconstituir(
                entidade.getId(),
                entidade.getTipo(),
                entidade.getTipo().categoriaPorNome(entidade.getCategoria()),
                entidade.getDescricao(),
                entidade.getValor()
        );
    }
}

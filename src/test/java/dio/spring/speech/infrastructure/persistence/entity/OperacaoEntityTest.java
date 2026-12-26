package dio.spring.speech.infrastructure.persistence.entity;

import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.domain.Tipo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OperacaoEntityTest {
    @Test
    void deConverteCategoriaEmNomeEPreservaOsCampos() {
        var operacao = Operacao.criar(
                Tipo.SAIDA,
                Categoria.porNome("LAZER"),
                "Cinema",
                new BigDecimal("35.50")
        );

        var entidade = OperacaoEntity.de(operacao);

        assertAll(
                () -> assertEquals(
                        operacao.getId(),
                        entidade.getId()
                ),
                () -> assertEquals(
                        Tipo.SAIDA,
                        entidade.getTipo()
                ),
                () -> assertEquals(
                        "LAZER",
                        entidade.getCategoria()
                ),
                () -> assertEquals(
                        "Cinema",
                        entidade.getDescricao()
                ),
                () -> assertEquals(
                        new BigDecimal("35.50"),
                        entidade.getValor()
                )
        );
    }

    @Test
    void paraReconstituiOperacaoComIdOriginal() {
        var id = UUID.randomUUID();

        var entidade = new OperacaoEntity(
                id,
                Tipo.ENTRADA,
                "SALARIO",
                "Salário",
                new BigDecimal("5000.00")
        );

        var operacao = OperacaoEntity.para(entidade);

        assertAll(
                () -> assertEquals(id, operacao.getId()),
                () -> assertEquals(Tipo.ENTRADA, operacao.getTipo()),
                () -> assertEquals(
                        Categoria.porNome("SALARIO"),
                        operacao.getCategoria()
                ),
                () -> assertEquals("Salário", operacao.getDescricao()),
                () -> assertEquals(
                        new BigDecimal("5000.00"),
                        operacao.getValor()
                )
        );
    }

    @Test
    void idaEVoltaPreservaDescricaoNulaECentavos() {
        var original = Operacao.criar(
                Tipo.SAIDA,
                Categoria.porNome("OUTROS"),
                null,
                new BigDecimal("0.01")
        );

        var resultado = OperacaoEntity.para(
                OperacaoEntity.de(original)
        );

        assertNull(resultado.getDescricao());
        assertEquals(original.getValor(), resultado.getValor());
        assertEquals(original.getId(), resultado.getId());
    }

    @Test
    void paraRejeitaCategoriaIncompativelComTipo() {
        var entidade = new OperacaoEntity(
                UUID.randomUUID(),
                Tipo.ENTRADA,
                "LAZER",
                null,
                BigDecimal.TEN
        );

        assertThrows(
                RegraDeNegocioException.class,
                () -> OperacaoEntity.para(entidade)
        );
    }
}
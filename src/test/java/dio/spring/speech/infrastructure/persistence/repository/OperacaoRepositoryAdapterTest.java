package dio.spring.speech.infrastructure.persistence.repository;

import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.persistence.entity.OperacaoEntity;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OperacaoRepositoryAdapterTest {

    private final OperacaoEntityRepository repository =
            mock(OperacaoEntityRepository.class);

    private final OperacaoRepositoryAdapter adapter =
            new OperacaoRepositoryAdapter(repository);

    private OperacaoEntity criarSaida() {
        return new OperacaoEntity(
                UUID.randomUUID(),
                Tipo.SAIDA,
                "LAZER",
                "Cinema",
                new BigDecimal("35.50")
        );
    }

    @Test
    void saveEnviaEntidadeEDevolveResultadoDoRepositorio() {
        var original = Operacao.criar(
                Tipo.SAIDA,
                Categoria.porNome("LAZER"),
                "Cinema",
                new BigDecimal("35.50")
        );

        var salva = new OperacaoEntity(
                original.getId(),
                Tipo.SAIDA,
                "LAZER",
                "Cinema atualizado",
                new BigDecimal("35.50")
        );

        when(repository.save(any(OperacaoEntity.class)))
                .thenReturn(salva);

        var resultado = adapter.save(original);

        var capturador = ArgumentCaptor.forClass(OperacaoEntity.class);

        verify(repository).save(capturador.capture());

        var enviada = capturador.getValue();

        assertAll(
                () -> assertEquals(original.getId(), enviada.getId()),
                () -> assertEquals(Tipo.SAIDA, enviada.getTipo()),
                () -> assertEquals("LAZER", enviada.getCategoria()),
                () -> assertEquals("Cinema", enviada.getDescricao()),
                () -> assertEquals(original.getValor(), enviada.getValor()),
                () -> assertEquals(salva.getId(), resultado.getId()),
                () -> assertEquals(
                        "Cinema atualizado",
                        resultado.getDescricao()
                ),
                () -> assertEquals(
                        original.getCategoria(),
                        resultado.getCategoria()
                )
        );
    }

    @Test
    void findByIdConverteEntidadeEncontrada() {
        var entidade = criarSaida();
        var id = entidade.getId();

        when(repository.findById(id))
                .thenReturn(Optional.of(entidade));

        var resultado = adapter.findById(id).orElseThrow();

        assertEquals(id, resultado.getId());

        assertEquals(
                Categoria.porNome("LAZER"),
                resultado.getCategoria()
        );

        verify(repository).findById(id);
    }

    @Test
    void findByIdPreservaOptionalVazio() {
        var id = UUID.randomUUID();

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        assertTrue(adapter.findById(id).isEmpty());

        verify(repository).findById(id);
    }

    @Test
    void findAllConverteTodasAsEntidades() {
        var saida = criarSaida();

        var entrada = new OperacaoEntity(
                UUID.randomUUID(),
                Tipo.ENTRADA,
                "SALARIO",
                null,
                new BigDecimal("5000.00")
        );

        when(repository.findAll())
                .thenReturn(List.of(saida, entrada));

        var resultado = adapter.findAll();

        assertEquals(
                List.of(saida.getId(), entrada.getId()),
                resultado.stream()
                        .map(Operacao::getId)
                        .toList()
        );

        verify(repository).findAll();
    }

    @Test
    void findAllPreservaListaVazia() {
        when(repository.findAll())
                .thenReturn(List.of());

        assertTrue(adapter.findAll().isEmpty());

        verify(repository).findAll();
    }

    @Test
    void findAllByTipoEncaminhaEnum() {
        var entidade = criarSaida();

        when(repository.findAllByTipo(Tipo.SAIDA))
                .thenReturn(List.of(entidade));

        var resultado = adapter.findAllByTipo(Tipo.SAIDA);

        assertEquals(1, resultado.size());

        assertEquals(
                entidade.getId(),
                resultado.getFirst().getId()
        );

        assertEquals(
                Tipo.SAIDA,
                resultado.getFirst().getTipo()
        );

        verify(repository).findAllByTipo(Tipo.SAIDA);
    }

    @Test
    void findAllByCategoriaConsultaPeloNome() {
        var categoria = Categoria.porNome("LAZER");

        when(repository.findAllByCategoria("LAZER"))
                .thenReturn(List.of(criarSaida()));

        var resultado = adapter.findAllByCategoria(categoria);

        assertEquals(1, resultado.size());

        assertEquals(
                categoria,
                resultado.getFirst().getCategoria()
        );

        verify(repository).findAllByCategoria("LAZER");
    }
}
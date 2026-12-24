package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.*;
import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.OperacaoRepository;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.OperacaoInterpretada;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OperacaoControllerTest {
    private static final ValidatorFactory fabrica = Validation.buildDefaultValidatorFactory();
    private final OperacaoRepository repository = mock(OperacaoRepository.class);
    private final TranscritorAudio transcritor = mock(TranscritorAudio.class);
    private final InterpretadorOperacao interpretador = mock(InterpretadorOperacao.class);
    private MockMvc mvc;

    @AfterAll
    static void fechar() {
        fabrica.close();
    }

    @BeforeEach
    void configurar() {
        var validador = new ValidadorOperacaoInterpretada(
                fabrica.getValidator()
        );

        var preparador = new PreparadorOperacaoPorAudio(
                transcritor,
                interpretador,
                validador
        );

        var controller = new OperacaoController(
                new PersistirOperacaoUseCase(repository),
                new ListarOperacoesUseCase(repository),
                new ObterOperacaoPorIdUseCase(repository),
                preparador
        );

        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    private Operacao criarSaida() {
        return Operacao.criar(
                Tipo.SAIDA,
                Categoria.porNome("LAZER"),
                "Cinema",
                new BigDecimal("35.50")
        );
    }

    @Nested
    @DisplayName("POST /operacoes")
    class CriacaoManual {

        @Test
        void criacaoManualNaoUsaIA() throws Exception {
            when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
            mvc.perform(post("/operacoes").contentType("application/json").content("""
                            {"tipo":"ENTRADA","categoria":"SALARIO","valor":5000}
                            """)).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.categoria").value("SALARIO"));
            verify(repository).save(any());
            verifyNoInteractions(transcritor, interpretador);
        }

        @Test
        void saidaManualContinuaExigindoCategoria() throws Exception {
            mvc.perform(post("/operacoes").contentType("application/json").content("""
                    {"tipo":"SAIDA","valor":50}
                    """)).andExpect(status().isBadRequest());
            verifyNoInteractions(repository, transcritor, interpretador);
        }
    }

    @Nested
    @DisplayName("POST /operacoes/audio")
    class CriacaoPorAudio {

        private MockMultipartHttpServletRequestBuilder requisicaoComAudio() {
            return multipart("/operacoes/audio").file("arquivo", new byte[]{1});
        }

        static Stream<Arguments> invalidas() {
            return Stream.of(
                    arguments("sem tipo", null, "OUTROS", null, "10"),
                    arguments("entrada sem categoria", Tipo.ENTRADA, null, null, "10"),
                    arguments("categoria incompatível", Tipo.SAIDA, "SALARIO", null, "10"),
                    arguments("categoria inexistente", Tipo.SAIDA, "XYZ", null, "10"),
                    arguments("descrição longa", Tipo.SAIDA, null, "a".repeat(256), "10"),
                    arguments("sem valor", Tipo.SAIDA, null, null, null),
                    arguments("zero", Tipo.SAIDA, null, null, "0"),
                    arguments("negativo", Tipo.SAIDA, null, null, "-5"),
                    arguments("três casas", Tipo.SAIDA, null, null, "1.999"),
                    arguments("14 inteiros", Tipo.SAIDA, null, null, "10000000000000"));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "  "})
        void saidaSemCategoriaSalvaComoOutros(String categoria) throws Exception {
            when(transcritor.transcrever(any())).thenReturn("Gastei cinquenta reais");
            when(interpretador.interpretar("Gastei cinquenta reais")).thenReturn(
                    new OperacaoInterpretada(Tipo.SAIDA, categoria, null, new BigDecimal("50")));
            when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

            mvc.perform(requisicaoComAudio()).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.categoria").value("OUTROS"))
                    .andExpect(jsonPath("$.id").exists());
            verify(repository).save(argThat(op -> op.getTipo() == Tipo.SAIDA
                    && op.getCategoria().name().equals("OUTROS")
                    && op.getValor().equals(new BigDecimal("50.00"))));
            verifyNoMoreInteractions(repository);
        }

        @Test
        void arquivoVazioInterrompeAntesDaTranscricao() throws Exception {
            mvc.perform(multipart("/operacoes/audio").file("arquivo", new byte[0]))
                    .andExpect(status().isBadRequest());
            verifyNoInteractions(transcritor, interpretador, repository);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", " "})
        void semFalaInterrompeAntesDaInterpretacao(String texto) throws Exception {
            when(transcritor.transcrever(any())).thenReturn(texto);
            mvc.perform(requisicaoComAudio()).andExpect(status().isBadRequest());
            verifyNoInteractions(interpretador, repository);
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidas")
        void rejeitaSemSalvar(String caso, Tipo tipo, String categoria,
                              String descricao, String valor) throws Exception {
            when(transcritor.transcrever(any())).thenReturn("fala");
            when(interpretador.interpretar("fala")).thenReturn(new OperacaoInterpretada(
                    tipo, categoria, descricao, valor == null ? null : new BigDecimal(valor)));
            mvc.perform(requisicaoComAudio()).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").exists());
            verifyNoInteractions(repository);
        }

        @Test
        void interpretacaoNulaNaoPersiste() throws Exception {
            when(transcritor.transcrever(any())).thenReturn("fala");
            when(interpretador.interpretar("fala")).thenReturn(null);
            mvc.perform(requisicaoComAudio()).andExpect(status().isBadRequest());
            verifyNoInteractions(repository);
        }

        @Test
        void transcricaoIndisponivelRetorna503() throws Exception {
            var falha = new ServicoIaIndisponivelException(
                    new RuntimeException("Falha simulada na transcrição.")
            );

            when(transcritor.transcrever(any()))
                    .thenThrow(falha);

            mvc.perform(requisicaoComAudio())
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.detail").value(
                            "O serviço de IA está indisponível. "
                                    + "Tente novamente mais tarde."
                    ));

            verifyNoInteractions(interpretador, repository);
        }

        @Test
        void interpretacaoIndisponivelRetorna503() throws Exception {
            String texto = "Gastei cinquenta reais";

            when(transcritor.transcrever(any()))
                    .thenReturn(texto);

            when(interpretador.interpretar(texto))
                    .thenThrow(
                            new ServicoIaIndisponivelException(
                                    new RuntimeException(
                                            "Falha simulada na interpretação."
                                    )
                            )
                    );

            mvc.perform(requisicaoComAudio())
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.status").value(503));

            verify(interpretador).interpretar(texto);
            verifyNoInteractions(repository);
        }
    }

    @Nested
    @DisplayName("GET /operacoes/{id}")
    class ConsultaPorId {

        @Test
        void obterPorIdRetornaOperacaoELinkSelf() throws Exception {
            var op = criarSaida();
            UUID id = op.getId();

            when(repository.findById(id))
                    .thenReturn(Optional.of(op));

            mvc.perform(get("/operacoes/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString()))
                    .andExpect(jsonPath("$.tipo").value("SAIDA"))
                    .andExpect(jsonPath("$.categoria").value("LAZER"))
                    .andExpect(jsonPath("$.descricao").value("Cinema"))
                    .andExpect(jsonPath("$.valor").value(35.50))
                    .andExpect(jsonPath("$.links[?(@.rel == 'self')].href")
                            .value(hasItem("http://localhost/operacoes/" + id)));

            verify(repository).findById(id);
        }

        @Test
        void idInexistenteRetorna404() throws Exception {
            UUID id = UUID.randomUUID();

            when(repository.findById(id))
                    .thenReturn(Optional.empty());

            mvc.perform(get("/operacoes/{id}", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail")
                            .value("Operação não encontrada: " + id));

            verify(repository).findById(id);
        }

        @Test
        void idMalformadoRetorna400() throws Exception {
            mvc.perform(get("/operacoes/{id}", "abc"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(repository);
        }
    }

    @Nested
    @DisplayName("GET /operacoes")
    class Listagem {

        @Test
        void semFiltrosListaTodasAsOperacoes() throws Exception {
            var saida = criarSaida();

            var entrada = Operacao.criar(
                    Tipo.ENTRADA,
                    Categoria.porNome("SALARIO"),
                    "Salário",
                    new BigDecimal("5000")
            );

            when(repository.findAll())
                    .thenReturn(List.of(saida, entrada));

            mvc.perform(get("/operacoes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(2))
                    .andExpect(jsonPath("$.content[*].id")
                            .value(containsInAnyOrder(
                                    saida.getId().toString(),
                                    entrada.getId().toString()
                            )));

            verify(repository).findAll();
        }

        @Test
        void semOperacoesRetornaListaVazia() throws Exception {
            when(repository.findAll())
                    .thenReturn(List.of());

            mvc.perform(get("/operacoes"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content").isEmpty());

            verify(repository).findAll();
        }

        @Test
        void filtraPorTipo() throws Exception {
            when(repository.findAllByTipo(Tipo.SAIDA))
                    .thenReturn(List.of(criarSaida()));

            mvc.perform(get("/operacoes")
                            .param("tipo", "SAIDA"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].tipo").value("SAIDA"));

            verify(repository).findAllByTipo(Tipo.SAIDA);
            verifyNoMoreInteractions(repository);
        }

        @Test
        void filtraPorCategoria() throws Exception {
            var categoria = Categoria.porNome("LAZER");

            when(repository.findAllByCategoria(categoria))
                    .thenReturn(List.of(criarSaida()));

            mvc.perform(get("/operacoes")
                            .param("categoria", "LAZER"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].categoria")
                            .value("LAZER"));

            verify(repository).findAllByCategoria(categoria);
            verifyNoMoreInteractions(repository);
        }

        @Test
        void filtrosCompativeisConsultamPorCategoria() throws Exception {
            var categoria = Categoria.porNome("LAZER");

            when(repository.findAllByCategoria(categoria))
                    .thenReturn(List.of(criarSaida()));

            mvc.perform(get("/operacoes")
                            .param("tipo", "SAIDA")
                            .param("categoria", "LAZER"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].tipo")
                            .value("SAIDA"))
                    .andExpect(jsonPath("$.content[0].categoria")
                            .value("LAZER"));

            verify(repository).findAllByCategoria(categoria);
            verifyNoMoreInteractions(repository);
        }

        @Test
        void filtrosIncompativeisRetornam400() throws Exception {
            mvc.perform(get("/operacoes")
                            .param("tipo", "ENTRADA")
                            .param("categoria", "LAZER"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail")
                            .value(containsString("LAZER")));

            verifyNoInteractions(repository);
        }

        @ParameterizedTest
        @CsvSource({
                "tipo, INVALIDO",
                "categoria, INEXISTENTE"
        })
        void filtroDesconhecidoRetorna400(String nome, String valor) throws Exception {
            mvc.perform(get("/operacoes")
                            .param(nome, valor))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").exists());

            verifyNoInteractions(repository);
        }
    }
}

package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.ConsultarSaldoUseCase;
import dio.spring.speech.domain.*;
import dio.spring.speech.infrastructure.ai.NarradorSaldo;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import dio.spring.speech.infrastructure.ai.SintetizadorVoz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SaldoControllerTest {
    private final OperacaoRepository repository = mock(OperacaoRepository.class);
    private final SintetizadorVoz sintetizador = mock(SintetizadorVoz.class);
    private final byte[] audio = {1, 2, 3};
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        var controller = new SaldoController(new ConsultarSaldoUseCase(repository), new NarradorSaldo(sintetizador));
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "100.00 | Seu saldo é de sessenta reais e cinquenta centavos.",
            "39.50 | Seu saldo está zerado.",
            "20.00 | Você está devendo dezenove reais e cinquenta centavos."
    })
    void calculaTodasAsOperacoesEEnviaSoAFrase(String entrada, String frase) throws Exception {
        when(repository.findAll()).thenReturn(List.of(
                Operacao.criar(Tipo.ENTRADA, Categoria.porNome("SALARIO"), "Privado", new BigDecimal(entrada)),
                Operacao.criar(Tipo.SAIDA, Categoria.porNome("LAZER"), null, new BigDecimal("30.00")),
                Operacao.criar(Tipo.SAIDA, Categoria.porNome("OUTROS"), null, new BigDecimal("9.50"))));
        when(sintetizador.sintetizar(frase)).thenReturn(audio);

        mvc.perform(get("/saldo").accept("audio/mpeg"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(content().contentType("audio/mpeg"))
                .andExpect(content().bytes(audio));

        verify(repository).findAll();
        verifyNoMoreInteractions(repository);
        verify(sintetizador).sintetizar(frase);
    }

    @Test
    void semOperacoesInformaSaldoZerado() throws Exception {
        when(repository.findAll()).thenReturn(List.of());
        when(sintetizador.sintetizar("Seu saldo está zerado.")).thenReturn(audio);
        mvc.perform(get("/saldo")).andExpect(status().isOk()).andExpect(content().bytes(audio));
    }

    @Test
    void falhaNaSinteseRetorna503() throws Exception {
        when(repository.findAll()).thenReturn(List.of());
        when(sintetizador.sintetizar(anyString()))
                .thenThrow(new ServicoIaIndisponivelException(new IOException("Falha simulada")));

        mvc.perform(get("/saldo"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value(
                        "O serviço de IA está indisponível. Tente novamente mais tarde."));
    }
}

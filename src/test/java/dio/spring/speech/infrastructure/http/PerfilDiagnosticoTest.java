package dio.spring.speech.infrastructure.http;

import dio.spring.speech.application.ConsultarSaldoUseCase;
import dio.spring.speech.infrastructure.ai.NarradorSaldo;
import dio.spring.speech.application.ListarOperacoesUseCase;
import dio.spring.speech.application.ObterOperacaoPorIdUseCase;
import dio.spring.speech.application.PersistirOperacaoUseCase;
import dio.spring.speech.infrastructure.ai.InterpretadorOperacao;
import dio.spring.speech.infrastructure.ai.TranscritorAudio;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class PerfilDiagnosticoTest {
    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @Import({
            AudioController.class,
            InterpretacaoController.class,
            SaldoController.class,
            OperacaoController.class
    })
    static class Config {
        @Bean
        ConsultarSaldoUseCase consultarSaldo() {
            return mock(ConsultarSaldoUseCase.class);
        }

        @Bean
        NarradorSaldo narradorSaldo() {
            return mock(NarradorSaldo.class);
        }


        @Bean
        TranscritorAudio transcritor() {
            return mock(TranscritorAudio.class);
        }

        @Bean
        InterpretadorOperacao interpretador() {
            return mock(InterpretadorOperacao.class);
        }

        @Bean
        PersistirOperacaoUseCase persistir() {
            return mock(PersistirOperacaoUseCase.class);
        }

        @Bean
        ListarOperacoesUseCase listar() {
            return mock(ListarOperacoesUseCase.class);
        }

        @Bean
        ObterOperacaoPorIdUseCase obter() {
            return mock(ObterOperacaoPorIdUseCase.class);
        }

        @Bean
        PreparadorOperacaoPorAudio preparador() {
            return mock(PreparadorOperacaoPorAudio.class);
        }
    }

    @ParameterizedTest(
            name = "Perfil {0} | diagnóstico habilitado = {1}"
    )
    @CsvSource({
            "default, false",
            "dev, false",
            "diagnostico, true"
    })
    void registraRotasConformePerfil(
            String perfil,
            boolean habilitado
    ) {
        try (var contexto =
                     new AnnotationConfigWebApplicationContext()) {

            contexto.setServletContext(new MockServletContext());

            contexto.getEnvironment().setActiveProfiles(perfil);

            contexto.register(Config.class);

            contexto.refresh();

            var mapeamento = contexto.getBean(
                    RequestMappingHandlerMapping.class
            );

            Set<String> rotas = mapeamento.getHandlerMethods()
                    .keySet()
                    .stream()
                    .flatMap(info ->
                            info.getMethodsCondition()
                                    .getMethods()
                                    .stream()
                                    .flatMap(metodo ->
                                            info.getPatternValues()
                                                    .stream()
                                                    .map(caminho ->
                                                            metodo + " " + caminho
                                                    )
                                    )
                    )
                    .collect(Collectors.toSet());

            assertAll(
                    () -> assertTrue(rotas.contains("GET /saldo")),
                    () -> assertEquals(
                            habilitado,
                            rotas.contains("POST /audios/transcrever")
                    ),
                    () -> assertEquals(
                            habilitado,
                            rotas.contains("POST /interpretacoes")
                    ),
                    () -> assertTrue(
                            rotas.contains("POST /operacoes/audio")
                    ),
                    () -> assertTrue(
                            rotas.contains("POST /operacoes")
                    ),
                    () -> assertTrue(
                            rotas.contains("GET /operacoes")
                    ),
                    () -> assertTrue(
                            rotas.contains("GET /operacoes/{id}")
                    )
            );
        }
    }
}

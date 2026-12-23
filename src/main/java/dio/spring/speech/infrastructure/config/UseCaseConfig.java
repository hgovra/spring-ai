package dio.spring.speech.infrastructure.config;

import dio.spring.speech.application.ListarOperacoesPorCategoriaUseCase;
import dio.spring.speech.application.ListarOperacoesPorTipoUseCase;
import dio.spring.speech.application.ListarOperacoesUseCase;
import dio.spring.speech.application.ObterOperacaoPorIdUseCase;
import dio.spring.speech.application.PersistirOperacaoUseCase;
import dio.spring.speech.domain.OperacaoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public PersistirOperacaoUseCase persistirOperacaoUseCase(OperacaoRepository operacaoRepository) {
        return new PersistirOperacaoUseCase(operacaoRepository);
    }

    @Bean
    public ListarOperacoesUseCase listarOperacoesUseCase(OperacaoRepository operacaoRepository) {
        return new ListarOperacoesUseCase(operacaoRepository);
    }

    @Bean
    public ListarOperacoesPorTipoUseCase listarOperacoesPorTipoUseCase(OperacaoRepository operacaoRepository) {
        return new ListarOperacoesPorTipoUseCase(operacaoRepository);
    }

    @Bean
    public ListarOperacoesPorCategoriaUseCase listarOperacoesPorCategoriaUseCase(OperacaoRepository operacaoRepository) {
        return new ListarOperacoesPorCategoriaUseCase(operacaoRepository);
    }

    @Bean
    public ObterOperacaoPorIdUseCase obterOperacaoPorIdUseCase(OperacaoRepository operacaoRepository) {
        return new ObterOperacaoPorIdUseCase(operacaoRepository);
    }
}

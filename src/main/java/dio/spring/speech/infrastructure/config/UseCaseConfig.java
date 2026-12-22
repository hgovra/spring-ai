package dio.spring.speech.infrastructure.config;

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
}

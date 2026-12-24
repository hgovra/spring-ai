package dio.spring.speech.infrastructure.http;

import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.OperacaoInterpretada;
import dio.spring.speech.infrastructure.http.request.OperacaoRequest;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ValidadorOperacaoInterpretada {

    private final Validator validator;

    public ValidadorOperacaoInterpretada(Validator validator) {
        this.validator = validator;
    }

    public OperacaoRequest validar(OperacaoInterpretada operacao) {
        if (operacao == null) {
            throw new RegraDeNegocioException(
                    "Não foi possível interpretar a operação."
            );
        }

        var requisicao = new OperacaoRequest(
                operacao.tipo(),
                operacao.categoria(),
                operacao.descricao(),
                operacao.valor()
        );

        var violacoes = validator.validate(requisicao);

        if (!violacoes.isEmpty()) {
            String mensagem = violacoes.stream()
                    .map(violacao -> violacao.getPropertyPath()
                            + " " + violacao.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));

            throw new RegraDeNegocioException(
                    "Operação interpretada inválida. " + mensagem
            );
        }

        return requisicao;
    }
}
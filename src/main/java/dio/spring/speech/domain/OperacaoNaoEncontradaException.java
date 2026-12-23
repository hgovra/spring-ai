package dio.spring.speech.domain;

import java.util.UUID;

public class OperacaoNaoEncontradaException extends RuntimeException {

    public OperacaoNaoEncontradaException(UUID id) {
        super("Operação não encontrada: " + id);
    }
}

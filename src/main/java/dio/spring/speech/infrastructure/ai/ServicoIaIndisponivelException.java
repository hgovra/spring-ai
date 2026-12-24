package dio.spring.speech.infrastructure.ai;

public class ServicoIaIndisponivelException extends RuntimeException {

    public ServicoIaIndisponivelException(Throwable causa) {
        super("Falha ao chamar o serviço de IA.", causa);
    }
}

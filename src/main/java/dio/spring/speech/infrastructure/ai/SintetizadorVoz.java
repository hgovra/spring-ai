package dio.spring.speech.infrastructure.ai;

public interface SintetizadorVoz {
    byte[] sintetizar(String texto);
}

package dio.spring.speech.infrastructure.http;

import dio.spring.speech.domain.OperacaoNaoEncontradaException;
import dio.spring.speech.domain.RegraDeNegocioException;
import dio.spring.speech.infrastructure.ai.ServicoIaIndisponivelException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RegraDeNegocioException.class)
    public ProblemDetail tratarErroCliente(RegraDeNegocioException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(OperacaoNaoEncontradaException.class)
    public ProblemDetail tratarNaoEncontrada(OperacaoNaoEncontradaException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarErroServidor(Exception e) {
        logger.error("Erro inesperado", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro inesperado.");
    }

    @ExceptionHandler(ServicoIaIndisponivelException.class)
    public ProblemDetail tratarFalhaIa(ServicoIaIndisponivelException e) {
        logger.error("Falha na chamada à OpenAI", e);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "O serviço de IA está indisponível. Tente novamente mais tarde.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        List<CampoInvalido> campos = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> new CampoInvalido(erro.getField(), erro.getDefaultMessage()))
                .toList();

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Há campos inválidos na requisição.");
        problema.setProperty("campos", campos);

        return handleExceptionInternal(e, problema, headers, status, request);
    }

    private record CampoInvalido(String campo, String mensagem) {
    }
}

package dio.spring.speech.domain;

import java.util.List;

public interface OperacaoRepository {
    Operacao save(Operacao operacao);

    List<Operacao> findAll();

    List<Operacao> findAllByTipo(Tipo tipo);

    List<Operacao> findAllByCategoria(Categoria categoria);
}
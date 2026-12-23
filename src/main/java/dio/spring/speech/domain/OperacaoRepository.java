package dio.spring.speech.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperacaoRepository {
    Operacao save(Operacao operacao);

    Optional<Operacao> findById(UUID id);

    List<Operacao> findAll();

    List<Operacao> findAllByTipo(Tipo tipo);

    List<Operacao> findAllByCategoria(Categoria categoria);
}
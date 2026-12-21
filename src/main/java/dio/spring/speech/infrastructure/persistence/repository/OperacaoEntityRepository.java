package dio.spring.speech.infrastructure.persistence.repository;

import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.persistence.entity.OperacaoEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface OperacaoEntityRepository extends CrudRepository<OperacaoEntity, UUID> {
    List<OperacaoEntity> findAllByTipo(Tipo tipo);

    List<OperacaoEntity> findAllByCategoria(String categoria);
}

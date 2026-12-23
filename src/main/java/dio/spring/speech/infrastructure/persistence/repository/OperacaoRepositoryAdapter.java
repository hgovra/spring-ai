package dio.spring.speech.infrastructure.persistence.repository;

import dio.spring.speech.domain.Categoria;
import dio.spring.speech.domain.Operacao;
import dio.spring.speech.domain.OperacaoRepository;
import dio.spring.speech.domain.Tipo;
import dio.spring.speech.infrastructure.persistence.entity.OperacaoEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OperacaoRepositoryAdapter implements OperacaoRepository {
    private final OperacaoEntityRepository repository;

    public OperacaoRepositoryAdapter(OperacaoEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public Operacao save(Operacao operacao) {
        var entidade = OperacaoEntity.de(operacao);
        return OperacaoEntity.para(repository.save(entidade));
    }

    @Override
    public Optional<Operacao> findById(UUID id) {
        return repository.findById(id).map(OperacaoEntity::para);
    }

    @Override
    public List<Operacao> findAll() {
        return repository.findAll().stream()
                .map(OperacaoEntity::para)
                .toList();
    }

    @Override
    public List<Operacao> findAllByTipo(Tipo tipo) {
        return repository.findAllByTipo(tipo).stream()
                .map(OperacaoEntity::para)
                .toList();
    }

    @Override
    public List<Operacao> findAllByCategoria(Categoria categoria) {
        return repository.findAllByCategoria(categoria.name()).stream()
                .map(OperacaoEntity::para)
                .toList();
    }
}

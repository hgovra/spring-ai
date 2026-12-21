package dio.spring.speech.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class Operacao {
    private UUID id;
    private Tipo tipo;
    private Categoria categoria;
    private String descricao;
    private BigDecimal valor;
}

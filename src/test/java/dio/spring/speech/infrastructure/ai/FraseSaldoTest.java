package dio.spring.speech.infrastructure.ai;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FraseSaldoTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "0.00 | Seu saldo está zerado.",
            "-0.01 | Você está devendo um centavo.",
            "0.50 | Seu saldo é de cinquenta centavos.",
            "-1.01 | Você está devendo um real e um centavo.",
            "1.00 | Seu saldo é de um real.",
            "-100 | Você está devendo cem reais.",
            "101.90 | Seu saldo é de cento e um reais e noventa centavos.",
            "1000 | Seu saldo é de mil reais.",
            "1145.25 | Seu saldo é de mil cento e quarenta e cinco reais e vinte e cinco centavos.",
            "1000000 | Seu saldo é de um milhão de reais.",
            "2000001 | Seu saldo é de dois milhões e um reais.",
            "1000000000000 | Seu saldo é de um trilhão de reais."
    })
    void falaEmReaisECentavos(String saldo, String esperado) {
        assertEquals(esperado, FraseSaldo.criar(new BigDecimal(saldo)));
    }
}

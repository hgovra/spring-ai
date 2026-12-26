package dio.spring.speech.infrastructure.ai;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

final class FraseSaldo {
    private static final String[] UNIDADES = {"", "um", "dois", "três", "quatro", "cinco",
            "seis", "sete", "oito", "nove", "dez", "onze", "doze", "treze", "quatorze",
            "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"};
    private static final String[] DEZENAS = {"", "", "vinte", "trinta", "quarenta", "cinquenta",
            "sessenta", "setenta", "oitenta", "noventa"};
    private static final String[] CENTENAS = {"", "cento", "duzentos", "trezentos", "quatrocentos",
            "quinhentos", "seiscentos", "setecentos", "oitocentos", "novecentos"};
    private static final String[] ESCALAS = {"", "mil", "milhão", "bilhão", "trilhão",
            "quadrilhão", "quintilhão", "sextilhão", "septilhão", "octilhão"};
    private static final BigInteger MIL = BigInteger.valueOf(1000);

    private FraseSaldo() {}

    static String criar(BigDecimal saldo) {
        if (saldo.signum() == 0) {
            return "Seu saldo está zerado.";
        }
        var partes = saldo.abs().movePointRight(2).toBigIntegerExact()
                .divideAndRemainder(BigInteger.valueOf(100));
        var reais = partes[0];
        int centavos = partes[1].intValueExact();
        var valores = new ArrayList<String>();
        if (reais.signum() > 0) {
            boolean milhoesExatos = reais.mod(BigInteger.valueOf(1_000_000)).signum() == 0;
            String moeda = milhoesExatos ? " de reais" : " reais";
            valores.add(reais.equals(BigInteger.ONE) ? "um real" : porExtenso(reais) + moeda);
        }
        if (centavos > 0) {
            valores.add(centavos == 1 ? "um centavo" : grupo(centavos) + " centavos");
        }
        String inicio = saldo.signum() < 0 ? "Você está devendo " : "Seu saldo é de ";
        return inicio + String.join(" e ", valores) + ".";
    }

    // Lê grupos de três algarismos, das unidades para os milhares, milhões etc.
    private static String porExtenso(BigInteger numero) {
        String texto = "";
        boolean ligarComE = false;
        for (int escala = 0; numero.signum() > 0; escala++) {
            var partes = numero.divideAndRemainder(MIL);
            numero = partes[0];
            int valor = partes[1].intValueExact();
            if (valor == 0) continue;

            String nome = ESCALAS[escala];
            if (escala >= 2 && valor > 1) nome = nome.replace("ão", "ões");
            String trecho = escala == 1 && valor == 1 ? "mil" : (grupo(valor) + " " + nome).strip();
            if (texto.isEmpty()) {
                texto = trecho;
                ligarComE = valor < 100 || valor % 100 == 0;
            } else {
                texto = trecho + (ligarComE ? " e " : " ") + texto;
                ligarComE = false;
            }
        }
        return texto;
    }

    private static String grupo(int valor) {
        if (valor == 100) return "cem";
        List<String> palavras = new ArrayList<>();
        if (valor >= 100) palavras.add(CENTENAS[valor / 100]);
        int resto = valor % 100;
        if (resto >= 20) {
            palavras.add(DEZENAS[resto / 10]);
            resto %= 10;
        }
        if (resto > 0) palavras.add(UNIDADES[resto]);
        return String.join(" e ", palavras);
    }
}

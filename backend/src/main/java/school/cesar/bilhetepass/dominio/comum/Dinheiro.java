package school.cesar.bilhetepass.dominio.comum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Dinheiro(BigDecimal valor) {
    public static final Dinheiro ZERO = new Dinheiro(BigDecimal.ZERO);

    public Dinheiro {
        Objects.requireNonNull(valor, "valor é obrigatório");
        if (valor.signum() < 0)
            throw new IllegalArgumentException("valor não pode ser negativo");
        valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinheiro de(String valor) {
        return new Dinheiro(new BigDecimal(valor));
    }

    public Dinheiro mais(Dinheiro outro)       { return new Dinheiro(valor.add(outro.valor)); }
    public Dinheiro vezes(int quantidade)      { return new Dinheiro(valor.multiply(BigDecimal.valueOf(quantidade))); }
    public String formatado()                  { return "R$ " + valor.toString().replace('.', ','); }
}

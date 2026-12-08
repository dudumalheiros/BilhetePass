package school.cesar.bilhetepass.dominio.eventos.programacaodoevento;

import java.time.LocalDateTime;
import java.util.Objects;
import org.apache.commons.lang3.Validate;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public record Apresentacao(String codigo, String nome, String palco, LocalDateTime inicio,
        LocalDateTime fim, boolean cancelada) implements IObjetoValor {
    public Apresentacao {
        codigo = Validate.notBlank(codigo).strip();
        nome = Validate.notBlank(nome).strip();
        palco = Validate.notBlank(palco).strip();
        Validate.isTrue(Objects.requireNonNull(inicio).isBefore(Objects.requireNonNull(fim)), "Duração inválida");
    }
}

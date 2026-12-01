package school.cesar.bilhetepass.dominio.comum;

import java.time.LocalDate;
import java.util.Objects;

public record Periodo(LocalDate inicio, LocalDate fim) {
    public Periodo {
        Objects.requireNonNull(inicio, "inicio é obrigatório");
        Objects.requireNonNull(fim, "fim é obrigatório");
        if (fim.isBefore(inicio))
            throw new IllegalArgumentException("fim não pode ser anterior ao início");
    }

    public boolean contem(LocalDate data) {
        return !data.isBefore(inicio) && !data.isAfter(fim);
    }

        public boolean sobrepoe(Periodo outro) {
        return !inicio.isAfter(outro.fim) && !outro.inicio.isAfter(fim);
    }
}

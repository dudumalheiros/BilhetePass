package school.cesar.bilhetepass.dominio.bilheteria;

import java.time.LocalDate;

public class LoteForaDeVigencia extends RuntimeException {
    public LoteForaDeVigencia(LocalDate data) {
        super("O lote não está vigente em " + data);
    }
}

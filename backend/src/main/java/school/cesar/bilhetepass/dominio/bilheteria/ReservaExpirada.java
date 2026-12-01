package school.cesar.bilhetepass.dominio.bilheteria;

import java.util.UUID;

public class ReservaExpirada extends RuntimeException {
    public ReservaExpirada(UUID reservaId) {
        super("A reserva " + reservaId + " não está mais válida");
    }
}

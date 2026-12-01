package school.cesar.bilhetepass.aplicacao;

import school.cesar.bilhetepass.dominio.bilheteria.Lote;
import school.cesar.bilhetepass.dominio.bilheteria.LoteRepository;
import java.time.Clock;

public class LiberarReservasExpiradas {
    private final LoteRepository lotes;
    private final Clock relogio;

    public LiberarReservasExpiradas(LoteRepository lotes, Clock relogio) {
        this.lotes = lotes;
        this.relogio = relogio;
    }

    public int executar() {
        int total = 0;
        for (Lote lote : lotes.todos()) {
            int liberadas = lote.liberarExpiradas(relogio.instant());
            if (liberadas > 0) {
                lotes.salvar(lote);
                total += liberadas;
            }
        }
        return total;
    }
}

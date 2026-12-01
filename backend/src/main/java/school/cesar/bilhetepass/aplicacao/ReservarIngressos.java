package school.cesar.bilhetepass.aplicacao;

import school.cesar.bilhetepass.dominio.bilheteria.*;
import java.time.Clock;
import java.time.Instant;

public class ReservarIngressos {
    private final LoteRepository lotes;
    private final Clock relogio;

    public ReservarIngressos(LoteRepository lotes, Clock relogio) {
        this.lotes = lotes;
        this.relogio = relogio;
    }

    public Resultado executar(String nomeDoLote, String comprador, int quantidade) {
        Lote lote = lotes.porNome(nomeDoLote)
                .orElseThrow(() -> new IllegalArgumentException("lote não encontrado: " + nomeDoLote));
        Instant agora = relogio.instant();
        try {
            Reserva reserva = lote.reservar(comprador, quantidade, agora);
            lotes.salvar(lote);
            return Resultado.aceita(reserva);
        } catch (LoteEsgotado e) {
            return Resultado.recusada(e.getMessage());
        } catch (LoteForaDeVigencia e) {
            return Resultado.recusada(e.getMessage());
        }
    }

    public record Resultado(boolean aceita, Reserva reserva, String motivo) {
        static Resultado aceita(Reserva r)      { return new Resultado(true, r, null); }
        static Resultado recusada(String motivo) { return new Resultado(false, null, motivo); }
        public boolean recusada()                { return !aceita; }
    }
}

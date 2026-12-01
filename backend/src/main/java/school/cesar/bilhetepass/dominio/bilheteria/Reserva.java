package school.cesar.bilhetepass.dominio.bilheteria;

import school.cesar.bilhetepass.dominio.comum.Dinheiro;
import java.time.Instant;
import java.util.UUID;

public class Reserva {
    private final UUID id;
    private final LoteId lote;
    private final String comprador;
    private final int quantidade;
    private final Dinheiro precoUnitario;
    private final Instant expiraEm;
    private boolean liberada;

    public Reserva(UUID id, LoteId lote, String comprador, int quantidade,
                   Dinheiro precoUnitario, Instant expiraEm) {
        this.id = id;
        this.lote = lote;
        this.comprador = comprador;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.expiraEm = expiraEm;
        this.liberada = false;
    }

    public static Reserva reconstituir(UUID id, LoteId lote, String comprador, int quantidade,
                                       Dinheiro precoUnitario, Instant expiraEm, boolean liberada) {
        Reserva r = new Reserva(id, lote, comprador, quantidade, precoUnitario, expiraEm);
        r.liberada = liberada;
        return r;
    }

    public boolean expirouEm(Instant agora) { return agora.isAfter(expiraEm); }
    public boolean liberada()               { return liberada; }
    void marcarLiberada()                   { this.liberada = true; }

    public Dinheiro total() { return precoUnitario.vezes(quantidade); }

    public UUID id()              { return id; }
    public LoteId lote()          { return lote; }
    public String comprador()     { return comprador; }
    public int quantidade()       { return quantidade; }
    public Instant expiraEm()     { return expiraEm; }
}

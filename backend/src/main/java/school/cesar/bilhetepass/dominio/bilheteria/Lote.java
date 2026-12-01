package school.cesar.bilhetepass.dominio.bilheteria;

import school.cesar.bilhetepass.dominio.comum.Dinheiro;
import school.cesar.bilhetepass.dominio.comum.Periodo;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Lote {
        public static final Duration PRAZO_DA_RESERVA = Duration.ofMinutes(15);

    private final LoteId id;
    private final String nome;
    private final Dinheiro preco;
    private final Periodo vigencia;
    private final int capacidade;
    private int confirmados;
    private final List<Reserva> reservas = new ArrayList<>();

    public Lote(LoteId id, String nome, Dinheiro preco, Periodo vigencia, int capacidade) {
        if (capacidade <= 0)
            throw new IllegalArgumentException("capacidade deve ser positiva");
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.vigencia = vigencia;
        this.capacidade = capacidade;
        this.confirmados = 0;
    }

        public int disponivel(Instant agora) {
        int bloqueadas = reservas.stream()
                .filter(r -> !r.liberada() && !r.expirouEm(agora))
                .mapToInt(Reserva::quantidade)
                .sum();
        return capacidade - confirmados - bloqueadas;
    }

        public Reserva reservar(String comprador, int quantidade, Instant agora) {
        if (quantidade <= 0)
            throw new IllegalArgumentException("quantidade deve ser positiva");
        if (!vigencia.contem(LocalDate.ofInstant(agora, java.time.ZoneId.systemDefault())))
            throw new LoteForaDeVigencia(LocalDate.ofInstant(agora, java.time.ZoneId.systemDefault()));

        int disponivel = disponivel(agora);
        if (quantidade > disponivel)
            throw new LoteEsgotado(disponivel);

        Reserva reserva = new Reserva(UUID.randomUUID(), id, comprador, quantidade,
                preco, agora.plus(PRAZO_DA_RESERVA));
        reservas.add(reserva);
        return reserva;
    }

        public int liberarExpiradas(Instant agora) {
        int liberadas = 0;
        for (Reserva r : reservas) {
            if (!r.liberada() && r.expirouEm(agora)) {
                r.marcarLiberada();
                liberadas += r.quantidade();
            }
        }
        return liberadas;
    }

        public void confirmar(UUID reservaId, Instant agora) {
        Reserva reserva = reservas.stream()
                .filter(r -> r.id().equals(reservaId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("reserva não encontrada"));
        if (reserva.liberada() || reserva.expirouEm(agora))
            throw new ReservaExpirada(reservaId);
        reserva.marcarLiberada();
        confirmados += reserva.quantidade();
    }

        public static Lote reconstituir(LoteId id, String nome, Dinheiro preco, Periodo vigencia,
                                    int capacidade, int confirmados, List<Reserva> reservas) {
        Lote lote = new Lote(id, nome, preco, vigencia, capacidade);
        lote.confirmados = confirmados;
        lote.reservas.addAll(reservas);
        return lote;
    }

    public boolean vigenteEm(LocalDate data) { return vigencia.contem(data); }
    public boolean sobrepoe(Lote outro)      { return vigencia.sobrepoe(outro.vigencia); }

    public LoteId id()              { return id; }
    public String nome()            { return nome; }
    public Dinheiro preco()         { return preco; }
    public Periodo vigencia()       { return vigencia; }
    public int capacidade()         { return capacidade; }
    public int confirmados()        { return confirmados; }
    public List<Reserva> reservas() { return Collections.unmodifiableList(reservas); }
}

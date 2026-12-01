package school.cesar.bilhetepass.infra.persistencia;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reserva")
class ReservaJpa {
    @Id
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lote_id", nullable = false)
    LoteJpa lote;

    @Column(nullable = false)
    String comprador;

    @Column(nullable = false)
    int quantidade;

    @Column(name = "preco_unitario", nullable = false, precision = 12, scale = 2)
    BigDecimal precoUnitario;

    @Column(name = "expira_em", nullable = false)
    Instant expiraEm;

    @Column(nullable = false)
    boolean liberada;
}

package school.cesar.bilhetepass.infra.persistencia;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lote")
class LoteJpa {
    @Id
    UUID id;

    @Column(nullable = false, unique = true)
    String nome;

    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal preco;

    @Column(name = "vigencia_inicio", nullable = false)
    LocalDate vigenciaInicio;

    @Column(name = "vigencia_fim", nullable = false)
    LocalDate vigenciaFim;

    @Column(nullable = false)
    int capacidade;

    @Column(nullable = false)
    int confirmados;

    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    List<ReservaJpa> reservas = new ArrayList<>();

        @Version
    long versao;
}

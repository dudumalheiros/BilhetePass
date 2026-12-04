package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;

@Entity
@Table(name = "FIL_FILA_ESPERA")
public class FilaEsperaJpa implements IAgregadoJpa<FilaEspera> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "FIL_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "FIL_COMPRADOR", updatable = false)
	@NotNull
	@Size(max = 100)
	private String comprador;

	@Column(name = "LOT_ID", updatable = false)
	@NotNull
	@Size(max = 40)
	private String lote;

	@Column(name = "FIL_ENTRADA_EM", updatable = false)
	@NotNull
	private Instant entradaEm;

	@Enumerated(EnumType.STRING)
	@Column(name = "FIL_SITUACAO", length = 20)
	@NotNull
	private SituacaoFilaEspera situacao;

	@Column(name = "FIL_OFERTA_VENCE_EM")
	private @Nullable Instant ofertaVenceEm;

	protected FilaEsperaJpa() {
	}

	public FilaEsperaJpa(@Nullable Long identificador, String comprador, String lote, Instant entradaEm,
			SituacaoFilaEspera situacao, @Nullable Instant ofertaVenceEm) {
		this.identificador = identificador;
		this.comprador = comprador;
		this.lote = lote;
		this.entradaEm = entradaEm;
		this.situacao = situacao;
		this.ofertaVenceEm = ofertaVenceEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public String getLote() {
		return lote;
	}

	public Instant getEntradaEm() {
		return entradaEm;
	}

	public SituacaoFilaEspera getSituacao() {
		return situacao;
	}

	public @Nullable Instant getOfertaVenceEm() {
		return ofertaVenceEm;
	}
}

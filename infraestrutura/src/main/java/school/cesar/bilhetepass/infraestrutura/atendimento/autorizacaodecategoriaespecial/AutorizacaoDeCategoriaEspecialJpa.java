package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import java.time.Instant;
import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

@Entity
@Table(name = "AUT_AUTORIZACAO_CATEGORIA")
public class AutorizacaoDeCategoriaEspecialJpa implements IAgregadoJpa<AutorizacaoDeCategoriaEspecial> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "AUT_ID")
	@Nullable Long id;

	@Column(name = "AUT_COMPRADOR")
	@NotNull
	@Size(max = 100)
	String comprador;

	@Column(name = "AUT_CATEGORIA")
	@NotNull
	@Size(max = 40)
	String categoria;

	@Column(name = "AUT_REFERENCIA_COMPROVANTE", columnDefinition = "text")
	@NotNull
	String referencia;

	@Column(name = "AUT_SITUACAO")
	@NotNull
	@Size(max = 10)
	String situacao;

	@Column(name = "AUT_RESPONSAVEL")
	@Nullable String responsavel;

	@Column(name = "AUT_DECIDIDA_EM")
	@Nullable Instant decididaEm;

	@Column(name = "AUT_INICIO")
	@Nullable Instant inicio;

	@Column(name = "AUT_VENCIMENTO")
	@Nullable Instant vencimento;

	@Column(name = "AUT_MOTIVO_RECUSA", columnDefinition = "text")
	@Nullable String motivo;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "EVE_ID")
	EventoJpa evento;

	protected AutorizacaoDeCategoriaEspecialJpa() {}

	public AutorizacaoDeCategoriaEspecialJpa(@Nullable Long id, String comprador, String categoria, String referencia, String situacao,
			@Nullable String responsavel, @Nullable Instant decididaEm, @Nullable Instant inicio,
			@Nullable Instant vencimento, @Nullable String motivo, EventoJpa evento) {
		this.id = id;
		this.comprador = comprador;
		this.categoria = categoria;
		this.referencia = referencia;
		this.situacao = situacao;
		this.responsavel = responsavel;
		this.decididaEm = decididaEm;
		this.inicio = inicio;
		this.vencimento = vencimento;
		this.motivo = motivo;
		this.evento = evento;
	}
}

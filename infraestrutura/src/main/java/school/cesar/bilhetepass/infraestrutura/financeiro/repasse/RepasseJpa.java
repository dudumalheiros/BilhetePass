package school.cesar.bilhetepass.infraestrutura.financeiro.repasse;

import java.math.BigDecimal;
import java.time.Instant;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;

@Entity
@Table(name = "REP_REPASSE")
public class RepasseJpa implements IAgregadoJpa<Repasse> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "REP_ID")
	@Nullable Long id;

	@Column(name = "EVE_ID")
	@NotNull
	@Size(max = 40)
	String evento;

	@Column(name = "REP_ORGANIZADOR")
	@NotNull
	@Size(max = 100)
	String organizador;

	@Column(name = "REP_CHAVE_PIX")
	@NotNull
	@Size(max = 140)
	String chavePix;

	@Column(name = "REP_BRUTO")
	@NotNull
	BigDecimal bruto;

	@Column(name = "REP_TAXA")
	@NotNull
	BigDecimal taxa;

	@Column(name = "REP_LIQUIDO")
	@NotNull
	BigDecimal liquido;

	@Column(name = "REP_SITUACAO")
	@NotNull
	@Size(max = 12)
	String situacao;

	@Column(name = "REP_SOLICITADO_EM")
	@NotNull
	Instant solicitadoEm;

	@Column(name = "REP_DECIDIDO_EM")
	@Nullable Instant decididoEm;

	@Column(name = "REP_RESPONSAVEL")
	@Nullable String responsavel;

	@Column(name = "REP_PROTOCOLO")
	@Nullable String protocolo;

	@Column(name = "REP_MOTIVO_RECUSA", columnDefinition = "text")
	@Nullable String motivoRecusa;

	protected RepasseJpa() {
	}
}

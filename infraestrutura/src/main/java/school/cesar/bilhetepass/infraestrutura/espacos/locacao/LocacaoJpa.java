package school.cesar.bilhetepass.infraestrutura.espacos.locacao;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;

@Entity
@Table(name = "LCC_LOCACAO")
public class LocacaoJpa implements IAgregadoJpa<Locacao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LCC_ID")
	@Nullable Long id;

	@Column(name = "ESP_ID")
	@NotNull
	@Size(max = 40)
	String espaco;

	@Column(name = "LCC_LOCATARIO")
	@NotNull
	@Size(max = 100)
	String locatario;

	@Column(name = "LCC_FINALIDADE")
	@NotNull
	@Size(max = 200)
	String finalidade;

	@Column(name = "LCC_PUBLICO")
	@NotNull
	int publico;

	@Column(name = "LCC_INICIO")
	@NotNull
	LocalDateTime inicio;

	@Column(name = "LCC_FIM")
	@NotNull
	LocalDateTime fim;

	@Column(name = "LCC_VALOR")
	@NotNull
	BigDecimal valor;

	@Column(name = "LCC_SITUACAO")
	@NotNull
	@Size(max = 24)
	String situacao;

	@Column(name = "LCC_SOLICITADA_EM")
	@NotNull
	Instant solicitadaEm;

	@Column(name = "LCC_FORMA_PAGAMENTO")
	@Nullable String forma;

	@Column(name = "LCC_PROTOCOLO")
	@Nullable String protocolo;

	@Column(name = "LCC_REEMBOLSO")
	@NotNull
	BigDecimal reembolso;

	protected LocacaoJpa() {
	}
}

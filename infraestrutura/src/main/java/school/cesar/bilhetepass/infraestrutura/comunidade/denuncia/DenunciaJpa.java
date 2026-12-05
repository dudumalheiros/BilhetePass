package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import java.time.Instant;
import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.infraestrutura.comunidade.publicacao.*;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

@Entity
@Table(name="DEN_DENUNCIA")
public class DenunciaJpa implements IAgregadoJpa<Denuncia> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DEN_ID")
	@Nullable Long id;

	@Column(name = "DEN_DENUNCIANTE")
	@NotNull
	@Size(max = 100)
	String autor;

	@Column(name = "DEN_MOTIVO", columnDefinition = "text")
	@NotNull
	String motivo;

	@Column(name = "DEN_RECEBIDA_EM")
	@NotNull
	Instant recebida;

	@Column(name = "DEN_DECISAO")
	@Nullable String decisao;

	@ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="PUB_ID")
	PublicacaoJpa publicacao;

	protected DenunciaJpa() {}

	public DenunciaJpa(@Nullable Long id, String autor, String motivo, Instant recebida, @Nullable String decisao,
			PublicacaoJpa publicacao) {
		this.id = id;
		this.autor = autor;
		this.motivo = motivo;
		this.recebida = recebida;
		this.decisao = decisao;
		this.publicacao = publicacao;
	}
}

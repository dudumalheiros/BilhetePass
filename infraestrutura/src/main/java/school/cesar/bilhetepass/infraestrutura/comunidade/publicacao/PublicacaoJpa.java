package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.jspecify.annotations.Nullable;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

@Entity
@Table(name="PUB_PUBLICACAO", uniqueConstraints=@UniqueConstraint(columnNames={"EVE_ID","PUB_AUTOR_AVALIACAO"}))
public class PublicacaoJpa implements IAgregadoJpa<Publicacao> {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PUB_ID")
	@Nullable Long id;

	@Column(name = "PUB_AUTOR")
	@NotNull
	@Size(max = 100)
	String autor;

	@Column(name = "PUB_TEXTO", columnDefinition = "text")
	@NotNull
	String texto;

	@Column(name = "PUB_TIPO")
	@NotNull
	@Size(max = 12)
	String tipo;

	@Column(name = "PUB_NOTA")
	@Nullable Integer nota;

	@Column(name = "PUB_APAGADA", nullable = false, columnDefinition = "boolean default false", updatable = false)
	boolean apagada;

	@Column(name = "PUB_OFICIAL")
	@NotNull
	boolean oficial;

	@Column(name = "PUB_PRESENCA_REVERTIDA")
	@NotNull
	boolean revertida;

	@Column(name = "PUB_AUTOR_AVALIACAO")
	@Nullable String avaliador;

	@ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="EVE_ID")
	EventoJpa evento;
	@ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="PUB_RESPOSTA_A")
	@Nullable PublicacaoJpa origem;
	@ElementCollection @CollectionTable(name="MOD_DECISAO_MODERACAO", joinColumns=@JoinColumn(name="PUB_ID"))
	@OrderColumn(name="MOD_IX")
	List<RegistroModeracaoJpa> historico = new ArrayList<>();

	public Long identificador() { return Objects.requireNonNull(id); }

	protected PublicacaoJpa() {}

	public PublicacaoJpa(@Nullable Long id, String autor, String texto, String tipo, @Nullable Integer nota,
			boolean oficial, boolean revertida, @Nullable String avaliador, EventoJpa evento,
			@Nullable PublicacaoJpa origem, List<RegistroModeracaoJpa> historico) {
		this.id = id;
		this.autor = autor;
		this.texto = texto;
		this.tipo = tipo;
		this.nota = nota;
		this.oficial = oficial;
		this.revertida = revertida;
		this.avaliador = avaliador;
		this.evento = evento;
		this.origem = origem;
		this.historico = new ArrayList<>(historico);
	}
}

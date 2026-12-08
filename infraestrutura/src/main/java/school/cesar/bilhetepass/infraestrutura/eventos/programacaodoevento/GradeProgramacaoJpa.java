package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Persistable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEvento;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa;

/**
 * Uma versão (rascunho ou publicada) da programação de um evento. O agregado
 * {@link ProgramacaoDoEvento} corresponde a uma ou duas linhas de GRA_GRADE com
 * o mesmo EVE_ID, gravadas e substituídas juntas pelo repositório.
 */
@Entity
@Table(name = "GRA_GRADE")
@IdClass(GradeProgramacaoJpaId.class)
public class GradeProgramacaoJpa implements IAgregadoJpa<ProgramacaoDoEvento>, Persistable<GradeProgramacaoJpaId> {
	@Id
	@Column(name = "EVE_ID", updatable = false)
	@NotNull
	@Size(max = EventoIdentificador.TAMANHO)
	private String evento;

	@Id
	@Enumerated(EnumType.STRING)
	@Column(name = "GRA_TIPO", length = 9, updatable = false)
	@NotNull
	private TipoGrade tipo;

	/** Declara a chave estrangeira para EVE_EVENTO; o valor gravado vem de {@link #evento}. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "EVE_ID", insertable = false, updatable = false)
	private @Nullable EventoJpa cadastro;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "PAL_PALCO", joinColumns = {
			@JoinColumn(name = "EVE_ID", referencedColumnName = "EVE_ID"),
			@JoinColumn(name = "GRA_TIPO", referencedColumnName = "GRA_TIPO") }, uniqueConstraints = @UniqueConstraint(columnNames = {
					"EVE_ID", "GRA_TIPO", "PAL_NOME" }))
	@OrderColumn(name = "PAL_IX")
	@Column(name = "PAL_NOME", nullable = false)
	private List<String> palcos;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "ATR_APRESENTACAO", joinColumns = {
			@JoinColumn(name = "EVE_ID", referencedColumnName = "EVE_ID"),
			@JoinColumn(name = "GRA_TIPO", referencedColumnName = "GRA_TIPO") }, uniqueConstraints = @UniqueConstraint(columnNames = {
					"EVE_ID", "GRA_TIPO", "ATR_CODIGO" }))
	@OrderColumn(name = "ATR_IX")
	private List<ApresentacaoJpa> apresentacoes;

	/**
	 * O repositório apaga as versões antigas e grava as novas na mesma transação,
	 * por isso toda instância criada pela aplicação é inserida com persist.
	 */
	@Transient
	private boolean nova = true;

	protected GradeProgramacaoJpa() {
		palcos = new ArrayList<>();
		apresentacoes = new ArrayList<>();
	}

	public GradeProgramacaoJpa(String evento, TipoGrade tipo, List<String> palcos,
			List<ApresentacaoJpa> apresentacoes) {
		this.evento = evento;
		this.tipo = tipo;
		this.palcos = new ArrayList<>(palcos);
		this.apresentacoes = new ArrayList<>(apresentacoes);
	}

	@PostLoad
	@PostPersist
	void marcarPersistida() {
		nova = false;
	}

	@Override
	public GradeProgramacaoJpaId getId() {
		return new GradeProgramacaoJpaId(evento, tipo);
	}

	@Override
	public boolean isNew() {
		return nova;
	}

	public String getEvento() {
		return evento;
	}

	public TipoGrade getTipo() {
		return tipo;
	}

	public List<String> getPalcos() {
		return palcos;
	}

	public List<ApresentacaoJpa> getApresentacoes() {
		return apresentacoes;
	}
}

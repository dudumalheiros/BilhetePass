package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

@Entity
@Table(name = "EVE_EVENTO")
public class EventoJpa implements IAgregadoJpa<Evento> {
	@Id
	@Column(name = "EVE_ID", updatable = false)
	@NotNull
	@Size(max = EventoIdentificador.TAMANHO)
	private String identificador;

	@Column(name = "EVE_NM", unique = true)
	@NotNull
	@Size(max = 100)
	private String nome;

	@Column(name="EVE_ORGANIZADOR", nullable=false, updatable=false, columnDefinition="varchar(100) default 'a'")
	private String organizador = "a";
	@Column(name="EVE_COTA_CORTESIAS", columnDefinition="integer default 0")
	int cota;
	@Column(name="EVE_CORTESIAS_EMITIDAS", columnDefinition="integer default 0")
	int emitidas;
	@jakarta.persistence.ElementCollection(fetch=FetchType.EAGER)
	@jakarta.persistence.CollectionTable(name="TIP_TIPO_INGRESSO", joinColumns=@JoinColumn(name="EVE_ID"))
	@jakarta.persistence.MapKeyColumn(name="TIP_CD")
	@Column(name="TIP_NM", nullable=false)
	java.util.Map<String,String> tipos = new java.util.LinkedHashMap<>();

	public String getOrganizador() { return organizador; }
	void definirOrganizador(String usuario) { organizador = usuario; }

	@Column(name = "EVE_DESCRICAO")
	@NotNull
	@Size(max = 1000)
	private String descricao;

	@Column(name = "LOC_ID")
	@NotNull
	@Size(max = LocalIdentificador.TAMANHO)
	private String local;

	@Column(name = "EVE_CATEGORIA", length = 20)
	@Enumerated(EnumType.STRING)
	@NotNull
	private CategoriaEvento categoria;

	@Column(name = "EVE_CLASSIFICACAO_ETARIA", length = 20)
	@Enumerated(EnumType.STRING)
	@NotNull
	private ClassificacaoEtaria classificacaoEtaria;

	@Column(name = "EVE_INICIO")
	@NotNull
	private LocalDateTime inicio;

	@Column(name = "EVE_TERMINO")
	@NotNull
	private LocalDateTime termino;

	@Enumerated(EnumType.STRING)
	@Column(name = "EVE_SITUACAO", length = 20)
	@NotNull
	private SituacaoEvento situacao;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "EVE_ID")
	@OrderColumn(name = "LOT_IX")
	private List<LoteJpa> lotes;

	@jakarta.persistence.ElementCollection(fetch=FetchType.EAGER)
	@jakarta.persistence.CollectionTable(name="CUP_CUPOM", joinColumns=@JoinColumn(name="EVE_ID"),
			uniqueConstraints=@jakarta.persistence.UniqueConstraint(columnNames={"EVE_ID","CUP_CD"}))
	@OrderColumn(name = "CUP_IX")
	private List<CupomJpa> cupons;

	protected EventoJpa() {
		lotes = new ArrayList<>();
		cupons = new ArrayList<>();
	}

	public EventoJpa(String identificador, String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria, String local, LocalDateTime inicio, LocalDateTime termino,
			SituacaoEvento situacao, List<LoteJpa> lotes, List<CupomJpa> cupons) {
		this.identificador = identificador;
		this.nome = nome;
		this.descricao = descricao;
		this.categoria = categoria;
		this.classificacaoEtaria = classificacaoEtaria;
		this.local = local;
		this.inicio = inicio;
		this.termino = termino;
		this.situacao = situacao;
		this.lotes = new ArrayList<>(lotes);
		this.cupons = new ArrayList<>(cupons);
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public String getLocal() {
		return local;
	}

	public CategoriaEvento getCategoria() {
		return categoria;
	}

	public ClassificacaoEtaria getClassificacaoEtaria() {
		return classificacaoEtaria;
	}

	public LocalDateTime getTermino() {
		return termino;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public SituacaoEvento getSituacao() {
		return situacao;
	}

	public List<LoteJpa> getLotes() {
		return lotes;
	}

	public List<CupomJpa> getCupons() {
		return cupons;
	}
}

package school.cesar.bilhetepass.dominio.eventos.evento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Evento implements IAgregado<EventoIdentificador> {
	public static final String SEM_LOTE_VALIDO_MODELO = "O evento %s não possui nenhum lote válido";
	public static final String CAPACIDADE_EXCEDIDA_MODELO = "A soma dos lotes %s excede a capacidade do local %s";
	public static final String JA_PUBLICADO_MODELO = "O evento %s já foi publicado";
	public static final String NAO_PUBLICADO_MODELO = "O evento %s não está publicado";
	public static final String JA_CANCELADO_MODELO = "O evento %s já está cancelado";
	public static final String VIGENCIA_INCOMPATIVEL_MODELO = "A nova data é incompatível com a vigência do lote %s";
	public static final String TERMINO_ANTERIOR_AO_INICIO = "O término do evento não pode ser anterior ao início";

	private final EventoIdentificador identificador;
	private final String nome;
	private final String descricao;
	private final CategoriaEvento categoria;
	private final ClassificacaoEtaria classificacaoEtaria;
	private final LocalIdentificador local;
	private final LocalDateTime inicio;
	private final LocalDateTime termino;
	private final SituacaoEvento situacao;
	private final List<Lote> lotes;
	private final List<Cupom> cupons;

	public Evento(EventoIdentificador identificador, String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria, LocalIdentificador local, LocalDateTime inicio,
			LocalDateTime termino, Optional<SituacaoEvento> situacao, Optional<List<Lote>> lotes,
			Optional<List<Cupom>> cupons) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Validate.notBlank(nome, "Nome do evento em branco");
		this.descricao = Objects.requireNonNull(descricao);
		this.categoria = Objects.requireNonNull(categoria);
		this.classificacaoEtaria = Objects.requireNonNull(classificacaoEtaria);
		this.local = Objects.requireNonNull(local);
		this.inicio = Objects.requireNonNull(inicio);
		this.termino = Objects.requireNonNull(termino);
		this.situacao = Objects.requireNonNull(situacao).orElse(SituacaoEvento.RASCUNHO);
		this.lotes = List.copyOf(Objects.requireNonNull(lotes).orElse(List.of()));
		this.cupons = List.copyOf(Objects.requireNonNull(cupons).orElse(List.of()));

		Validate.isTrue(!termino.isBefore(inicio), TERMINO_ANTERIOR_AO_INICIO);
	}

	public Evento alterar(String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria) {
		return new Evento(identificador, nome, descricao, categoria, classificacaoEtaria, local, inicio, termino,
				Optional.of(situacao), Optional.of(lotes), Optional.of(cupons));
	}

	public Evento publicar(LocalDateTime agora, int capacidadeDoLocal) {
		Objects.requireNonNull(agora);

		Validate.validState(situacao == SituacaoEvento.RASCUNHO, JA_PUBLICADO_MODELO, identificador);
		Validate.validState(possuiLoteValido(agora), SEM_LOTE_VALIDO_MODELO, identificador);

		var soma = somaDasQuantidadesDosLotes();
		Validate.validState(soma <= capacidadeDoLocal, CAPACIDADE_EXCEDIDA_MODELO, soma, capacidadeDoLocal);

		return comSituacao(SituacaoEvento.PUBLICADO);
	}

	public Evento reagendar(LocalDateTime novoInicio, LocalDateTime novoTermino) {
		Objects.requireNonNull(novoInicio);
		Objects.requireNonNull(novoTermino);

		Validate.validState(situacao == SituacaoEvento.PUBLICADO, NAO_PUBLICADO_MODELO, identificador);

		for (var lote : lotes) {
			Validate.validState(!novoInicio.isBefore(lote.getVigencia().getFim()), VIGENCIA_INCOMPATIVEL_MODELO,
					lote.getIdentificador().orElseThrow());
		}

		return new Evento(identificador, nome, descricao, categoria, classificacaoEtaria, local, novoInicio,
				novoTermino, Optional.of(situacao), Optional.of(lotes), Optional.of(cupons));
	}

	public Evento cancelar() {
		Validate.validState(situacao != SituacaoEvento.CANCELADO, JA_CANCELADO_MODELO, identificador);
		Validate.validState(situacao == SituacaoEvento.PUBLICADO, NAO_PUBLICADO_MODELO, identificador);

		return comSituacao(SituacaoEvento.CANCELADO);
	}

	public int somaDasQuantidadesDosLotes() {
		return lotes.stream().mapToInt(Lote::getQuantidade).sum();
	}

	public boolean possuiLoteValido(LocalDateTime agora) {
		Objects.requireNonNull(agora);

		return lotes.stream().anyMatch(lote -> lote.valido(agora));
	}

	public Optional<LocalDateTime> getTerminoDasVendas() {
		return lotes.stream().map(lote -> lote.getVigencia().getFim()).max(LocalDateTime::compareTo);
	}

	public boolean publicado() {
		return situacao != SituacaoEvento.RASCUNHO;
	}

	private Evento comSituacao(SituacaoEvento novaSituacao) {
		return new Evento(identificador, nome, descricao, categoria, classificacaoEtaria, local, inicio, termino,
				Optional.of(novaSituacao), Optional.of(lotes), Optional.of(cupons));
	}

	@Override
	public Optional<EventoIdentificador> getIdentificador() {
		return Optional.of(identificador);
	}

	public String getNome() {
		return nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public CategoriaEvento getCategoria() {
		return categoria;
	}

	public ClassificacaoEtaria getClassificacaoEtaria() {
		return classificacaoEtaria;
	}

	public LocalIdentificador getLocal() {
		return local;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public LocalDateTime getTermino() {
		return termino;
	}

	public SituacaoEvento getSituacao() {
		return situacao;
	}

	public List<Lote> getLotes() {
		return lotes;
	}

	public List<Cupom> getCupons() {
		return cupons;
	}
}

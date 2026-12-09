package school.cesar.bilhetepass.dominio.eventos.evento;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Evento implements IAgregado<EventoIdentificador> {
	public static final String SEM_LOTE_VALIDO_MODELO = "O evento %s não possui nenhum lote válido";
	public static final String CAPACIDADE_EXCEDIDA_MODELO = "A soma dos lotes %s excede a capacidade do local %s";
	public static final String JA_PUBLICADO_MODELO = "O evento %s já foi publicado";
	public static final String NAO_PUBLICADO_MODELO = "O evento %s não está publicado";
	public static final String CUPOM_SEM_PERIODO_DE_VENDAS = "Cadastre um lote ou informe o início e o fim da campanha.";
	public static final String CUPOM_FORA_DO_PERIODO_DE_VENDAS = "A validade do cupom deve estar dentro do período de vendas do evento.";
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
	private final List<TipoIngresso> tipos;
	private final int cotaCortesias;
	private final int cortesiasEmitidas;

	public Evento(EventoIdentificador identificador, String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria, LocalIdentificador local, LocalDateTime inicio,
			LocalDateTime termino, Optional<SituacaoEvento> situacao, Optional<List<Lote>> lotes,
			Optional<List<Cupom>> cupons) {
		this(identificador, nome, descricao, categoria, classificacaoEtaria, local, inicio, termino, situacao, lotes,
				cupons, lotes.orElse(List.of()).stream().map(Lote::getCodigoTipo).distinct()
						.map(codigo -> new TipoIngresso(codigo, codigo)).toList(), 0, 0);
	}

	public static Evento reconstituir(EventoIdentificador identificador, String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria, LocalIdentificador local, LocalDateTime inicio,
			LocalDateTime termino, Optional<SituacaoEvento> situacao, Optional<List<Lote>> lotes,
			Optional<List<Cupom>> cupons, List<TipoIngresso> tipos, int cotaCortesias, int cortesiasEmitidas) {
		return new Evento(identificador, nome, descricao, categoria, classificacaoEtaria, local, inicio, termino, situacao, lotes, cupons, tipos, cotaCortesias, cortesiasEmitidas);
	}

	private Evento(EventoIdentificador identificador, String nome, String descricao, CategoriaEvento categoria,
			ClassificacaoEtaria classificacaoEtaria, LocalIdentificador local, LocalDateTime inicio,
			LocalDateTime termino, Optional<SituacaoEvento> situacao, Optional<List<Lote>> lotes,
			Optional<List<Cupom>> cupons, List<TipoIngresso> tipos, int cotaCortesias, int cortesiasEmitidas) {
		this.tipos = List.copyOf(tipos);
		this.cotaCortesias = cotaCortesias;
		this.cortesiasEmitidas = cortesiasEmitidas;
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
				Optional.of(situacao), Optional.of(lotes), Optional.of(cupons), tipos, cotaCortesias, cortesiasEmitidas);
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
				novoTermino, Optional.of(situacao), Optional.of(lotes), Optional.of(cupons), tipos, cotaCortesias, cortesiasEmitidas);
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
				Optional.of(novaSituacao), Optional.of(lotes), Optional.of(cupons), tipos, cotaCortesias, cortesiasEmitidas);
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

	public List<TipoIngresso> getTipos() {
		return tipos;
	}

	public int getCotaCortesias() {
		return cotaCortesias;
	}

	public int getCortesiasEmitidas() {
		return cortesiasEmitidas;
	}

	private Evento oferta(List<TipoIngresso> novosTipos, List<Lote> novosLotes, List<Cupom> campanhas, int cota, int emitidas) {
		return new Evento(identificador, nome, descricao, categoria, classificacaoEtaria, local, inicio, termino,
				Optional.of(situacao), Optional.of(novosLotes), Optional.of(campanhas), novosTipos, cota, emitidas);
	}

	Evento comTipo(TipoIngresso tipo, boolean alterar) {
		var lista = new ArrayList<>(tipos);
		boolean existe = lista.removeIf(t -> t.codigo().equals(tipo.codigo()));
		Validate.validState(existe == alterar, "Cadastro de tipo incompatível com a operação");
		lista.add(tipo);
		return oferta(lista, lotes, cupons, cotaCortesias, cortesiasEmitidas);
	}

	Evento semTipo(String codigo) {
		Validate.validState(lotes.stream().noneMatch(l -> l.getCodigoTipo().equals(codigo)), "O tipo ainda possui lotes");
		var lista = new ArrayList<>(tipos);
		if (!lista.removeIf(t -> t.codigo().equals(codigo))) throw new NoSuchElementException("Tipo inexistente");
		return oferta(lista, lotes, cupons, cotaCortesias, cortesiasEmitidas);
	}

	Evento comLote(Lote novo, boolean alterar, int comprometidas, int capacidade) {
		Validate.isTrue(novo.getVigencia().getInicio().isBefore(novo.getVigencia().getFim()), "Período vazio");
		Validate.validState(tipos.stream().anyMatch(t -> t.codigo().equals(novo.getCodigoTipo())), "Tipo inexistente");
		Validate.validState(novo.getQuantidade() >= comprometidas, "Há unidades comprometidas");
		var lista = new ArrayList<>(lotes);
		var anterior = lista.stream().filter(l -> l.getIdentificador().equals(novo.getIdentificador())).findFirst();
		Validate.validState(anterior.isPresent() == alterar, "Cadastro de lote incompatível com a operação");
		anterior.ifPresent(lista::remove);
		lista.add(anterior.filter(Lote::isEncerrado).isPresent() ? novo.encerrar() : novo);
		Validate.validState(lista.stream().mapToLong(Lote::getQuantidade).sum() <= capacidade, "Capacidade excedida");
		return oferta(tipos, lista, cupons, cotaCortesias, cortesiasEmitidas);
	}

	private Lote lote(LoteIdentificador id) {
		return lotes.stream().filter(l -> l.getIdentificador().orElseThrow().equals(id)).findFirst().orElseThrow();
	}

	Evento encerrarLote(LoteIdentificador id) {
		var atual = lote(id);
		var lista = new ArrayList<>(lotes);
		lista.set(lista.indexOf(atual), atual.encerrar());
		return oferta(tipos, lista, cupons, cotaCortesias, cortesiasEmitidas);
	}

	Evento excluirLote(LoteIdentificador id, boolean possuiHistorico) {
		var atual = lote(id);
		Validate.validState(!possuiHistorico, "Lote com histórico só pode ser encerrado");
		var lista = new ArrayList<>(lotes);
		lista.remove(atual);
		return oferta(tipos, lista, cupons, cotaCortesias, cortesiasEmitidas);
	}

	Evento redistribuir(LoteIdentificador origem, LoteIdentificador destino, int quantidade, int comprometidas) {
		Validate.isTrue(quantidade > 0 && !origem.equals(destino), "Informe lotes distintos e quantidade positiva");
		var de = lote(origem);
		var para = lote(destino);
		Validate.validState(quantidade <= de.getQuantidade() - comprometidas, "Saldo livre insuficiente");
		var lista = new ArrayList<>(lotes);
		lista.set(lista.indexOf(de), de.comQuantidade(de.getQuantidade() - quantidade));
		lista.set(lista.indexOf(para), para.comQuantidade(Math.addExact(para.getQuantidade(), quantidade)));
		return oferta(tipos, lista, cupons, cotaCortesias, cortesiasEmitidas);
	}

	Evento comCampanha(Cupom nova, boolean alterar) {
		Validate.isTrue(dentroDoPeriodoDeVendas(nova.getVigencia()), CUPOM_FORA_DO_PERIODO_DE_VENDAS);
		var anterior = cupons.stream().filter(c -> c.getIdentificador().equals(nova.getIdentificador())).findFirst();
		Validate.validState(anterior.isPresent() == alterar, "Código de campanha incompatível com a operação");
		var lista = new ArrayList<>(cupons);
		anterior.ifPresent(lista::remove);
		lista.add(nova.comHistorico(anterior.map(Cupom::getUsos).orElse(0), anterior.map(Cupom::isAtivo).orElse(true)));
		return oferta(tipos, lotes, lista, cotaCortesias, cortesiasEmitidas);
	}

	/**
	 * Completa a validade informada para uma campanha: o início ausente passa a ser
	 * o início das vendas e o fim ausente, o fim das vendas. Sem nenhuma das datas,
	 * a campanha vale durante todo o período de vendas do evento.
	 */
	public Periodo vigenciaDeCampanha(Optional<LocalDateTime> inicio, Optional<LocalDateTime> fim) {
		Objects.requireNonNull(inicio);
		Objects.requireNonNull(fim);

		var inicioDasVendas = lotes.stream().map(l -> l.getVigencia().getInicio()).min(LocalDateTime::compareTo);
		var terminoDasVendas = getTerminoDasVendas();
		var inicioEfetivo = inicio.or(() -> inicioDasVendas);
		var fimEfetivo = fim.or(() -> terminoDasVendas);
		Validate.isTrue(inicioEfetivo.isPresent() && fimEfetivo.isPresent(), CUPOM_SEM_PERIODO_DE_VENDAS);
		Validate.isTrue(inicioEfetivo.orElseThrow().isBefore(fimEfetivo.orElseThrow()), CUPOM_FORA_DO_PERIODO_DE_VENDAS);
		return new Periodo(inicioEfetivo.orElseThrow(), fimEfetivo.orElseThrow());
	}

	/**
	 * O cupom começa a valer dentro do período de vendas, que vai do início do
	 * primeiro lote ao fim do último, e vence até o término do evento. Sem lotes,
	 * ainda não há período de vendas e vale apenas o limite do término.
	 */
	private boolean dentroDoPeriodoDeVendas(Periodo vigencia) {
		var inicioDasVendas = lotes.stream().map(l -> l.getVigencia().getInicio()).min(LocalDateTime::compareTo);
		var terminoDasVendas = getTerminoDasVendas();
		return !vigencia.getFim().isAfter(termino)
				&& inicioDasVendas.map(inicio -> !vigencia.getInicio().isBefore(inicio)).orElse(true)
				&& terminoDasVendas.map(fim -> vigencia.getInicio().isBefore(fim)).orElse(true);
	}

	Evento desativarCampanha(CupomCodigo codigo) {
		var cupom = cupons.stream().filter(c -> c.getIdentificador().orElseThrow().equals(codigo)).findFirst().orElseThrow();
		var lista = new ArrayList<>(cupons);
		lista.set(lista.indexOf(cupom), cupom.comHistorico(cupom.getUsos(), false));
		return oferta(tipos, lotes, lista, cotaCortesias, cortesiasEmitidas);
	}

	Evento comCota(int cota) {
		Validate.isTrue(cota >= cortesiasEmitidas, "Cota inferior às cortesias já emitidas");
		return oferta(tipos, lotes, cupons, cota, cortesiasEmitidas);
	}

	Evento consumirCortesia(int vagasDisponiveis) {
		Validate.validState(vagasDisponiveis > 0 && cotaCortesias > cortesiasEmitidas, "Sem vaga ou cota para cortesia");
		return oferta(tipos, lotes, cupons, cotaCortesias, cortesiasEmitidas + 1);
	}

	public List<Lote> getLotes() {
		return lotes;
	}

	public List<Cupom> getCupons() {
		return cupons;
	}
}

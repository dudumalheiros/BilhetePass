package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public final class PedidoIngresso implements IObjetoValor {
	public static final String CATEGORIA_MEIA_ENTRADA = "Meia-entrada";

	private final LoteIdentificador lote;
	private final Optional<String> categoria;
	private final Dinheiro preco;
	private final Optional<Titular> titular;
	private final Optional<CodigoValidacao> codigoValidacao;
	private final List<CodigoValidacao> codigosSubstituidos;
	private final SituacaoIngresso situacao;
	private final List<RegistroCheckin> checkins;

	public PedidoIngresso(LoteIdentificador lote, Optional<String> categoria, Dinheiro preco, Optional<Titular> titular,
			Optional<CodigoValidacao> codigoValidacao) {
		this(lote, categoria, preco, titular, codigoValidacao, List.of(), SituacaoIngresso.VALIDO, List.of());
	}

	public PedidoIngresso(LoteIdentificador lote, Optional<String> categoria, Dinheiro preco, Optional<Titular> titular,
			Optional<CodigoValidacao> codigoValidacao, List<CodigoValidacao> codigosSubstituidos,
			SituacaoIngresso situacao, List<RegistroCheckin> checkins) {
		this.lote = Objects.requireNonNull(lote);
		this.categoria = Objects.requireNonNull(categoria);
		this.categoria.ifPresent(c -> Validate.notBlank(c, "Categoria do ingresso em branco"));
		this.preco = Objects.requireNonNull(preco);
		this.titular = Objects.requireNonNull(titular);
		this.codigoValidacao = Objects.requireNonNull(codigoValidacao);
		this.codigosSubstituidos = List.copyOf(codigosSubstituidos);
		this.situacao = Objects.requireNonNull(situacao);
		this.checkins = List.copyOf(checkins);
		Validate.isTrue(situacao != SituacaoIngresso.UTILIZADO || getCheckinAtivo().isPresent(),
				"Um ingresso utilizado deve possuir um check-in não revertido");
	}

	public static PedidoIngresso reservar(LoteVenda lote, Optional<String> categoria) {
		Objects.requireNonNull(lote);
		Objects.requireNonNull(categoria);

		var meiaEntrada = categoria.filter(CATEGORIA_MEIA_ENTRADA::equals).isPresent();
		var preco = meiaEntrada ? lote.getPreco().metade() : lote.getPreco();
		return new PedidoIngresso(lote.getIdentificador(), categoria, preco, Optional.empty(), Optional.empty());
	}

	public PedidoIngresso comTitular(Titular novoTitular) {
		Objects.requireNonNull(novoTitular);

		return copiar(Optional.of(novoTitular), codigoValidacao, codigosSubstituidos, situacao, checkins);
	}

	public PedidoIngresso emitir() {
		Validate.validState(titular.isPresent(), "O ingresso não possui titular");

		return copiar(titular, Optional.of(CodigoValidacao.gerar()), codigosSubstituidos, situacao, checkins);
	}

	/**
	 * Passa o ingresso a um novo titular e substitui o código de validação. O
	 * código anterior é guardado para que a portaria possa informar que ele foi
	 * substituído.
	 */
	public PedidoIngresso transferir(Titular novoTitular) {
		Objects.requireNonNull(novoTitular);

		var substituidos = new ArrayList<>(codigosSubstituidos);
		codigoValidacao.ifPresent(substituidos::add);
		return copiar(Optional.of(novoTitular), Optional.of(CodigoValidacao.gerar()), substituidos, situacao, checkins);
	}

	public PedidoIngresso cancelar() {
		return copiar(titular, codigoValidacao, codigosSubstituidos, SituacaoIngresso.CANCELADO, checkins);
	}

	public PedidoIngresso invalidar() {
		return copiar(titular, codigoValidacao, codigosSubstituidos, SituacaoIngresso.INVALIDADO, checkins);
	}

	public PedidoIngresso utilizar(Instant agora, String operador) {
		var registros = new ArrayList<>(checkins);
		registros.add(RegistroCheckin.registrar(agora, operador));
		return copiar(titular, codigoValidacao, codigosSubstituidos, SituacaoIngresso.UTILIZADO, registros);
	}

	/** Reverte o último check-in, preservando-o no histórico, e devolve o ingresso ao estado válido. */
	public PedidoIngresso reverterUtilizacao(Instant agora, String operador) {
		var ativo = getCheckinAtivo().orElseThrow(() -> new IllegalStateException("O ingresso não foi utilizado"));
		var registros = new ArrayList<>(checkins);
		registros.set(registros.lastIndexOf(ativo), ativo.reverter(agora, operador));
		return copiar(titular, codigoValidacao, codigosSubstituidos, SituacaoIngresso.VALIDO, registros);
	}

	private PedidoIngresso copiar(Optional<Titular> novoTitular, Optional<CodigoValidacao> novoCodigo,
			List<CodigoValidacao> novosSubstituidos, SituacaoIngresso novaSituacao, List<RegistroCheckin> novosCheckins) {
		return new PedidoIngresso(lote, categoria, preco, novoTitular, novoCodigo, novosSubstituidos, novaSituacao,
				novosCheckins);
	}

	public boolean isValido() {
		return situacao == SituacaoIngresso.VALIDO;
	}

	/** Cortesia e categorias especiais, como a meia-entrada, são nominais e intransferíveis. */
	public boolean isTransferivel() {
		return categoria.isEmpty();
	}

	/** O ingresso ocupa uma unidade do lote, exceto se foi cancelado ou invalidado. */
	public boolean isComprometido() {
		return situacao == SituacaoIngresso.VALIDO || situacao == SituacaoIngresso.UTILIZADO;
	}

	public boolean possuiCodigoAtual(CodigoValidacao codigo) {
		Objects.requireNonNull(codigo);

		return codigoValidacao.filter(codigo::equals).isPresent();
	}

	public boolean possuiCodigoSubstituido(CodigoValidacao codigo) {
		Objects.requireNonNull(codigo);

		return codigosSubstituidos.contains(codigo);
	}

	public Optional<RegistroCheckin> getCheckinAtivo() {
		return checkins.stream().filter(registro -> !registro.isRevertido()).reduce((anterior, ultimo) -> ultimo);
	}

	public LoteIdentificador getLote() {
		return lote;
	}

	public Optional<String> getCategoria() {
		return categoria;
	}

	public Dinheiro getPreco() {
		return preco;
	}

	public Optional<Titular> getTitular() {
		return titular;
	}

	public Optional<CodigoValidacao> getCodigoValidacao() {
		return codigoValidacao;
	}

	public List<CodigoValidacao> getCodigosSubstituidos() {
		return codigosSubstituidos;
	}

	public SituacaoIngresso getSituacao() {
		return situacao;
	}

	public List<RegistroCheckin> getCheckins() {
		return checkins;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (PedidoIngresso) objeto;
		return lote.equals(outro.lote) && categoria.equals(outro.categoria) && preco.equals(outro.preco)
				&& titular.equals(outro.titular) && codigoValidacao.equals(outro.codigoValidacao)
				&& codigosSubstituidos.equals(outro.codigosSubstituidos) && situacao == outro.situacao
				&& checkins.equals(outro.checkins);
	}

	@Override
	public int hashCode() {
		return Objects.hash(lote, categoria, preco, titular, codigoValidacao, codigosSubstituidos, situacao, checkins);
	}
}

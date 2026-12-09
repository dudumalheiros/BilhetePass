package school.cesar.bilhetepass.dominio.vendas.filaespera;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;

/**
 * Posição de um comprador na fila de espera de um lote esgotado. Cada oferta
 * é de uma única unidade.
 */
public final class FilaEspera implements IAgregado<FilaEsperaIdentificador> {
	public static final Duration OFERTA_PRAZO = Duration.ofMinutes(15);

	public static final String SEM_OFERTA = "A entrada na fila não possui oferta";
	public static final String NAO_AGUARDA = "A entrada na fila não está aguardando uma oferta";
	public static final String OFERTA_VENCIDA = "A oferta está vencida";
	public static final String NAO_ATIVA = "A entrada na fila não está ativa";
	public static final String OFERTA_VIGENTE = "A oferta ainda está vigente";

	private final Optional<FilaEsperaIdentificador> identificador;
	private final String comprador;
	private final LoteIdentificador lote;
	private final Instant entradaEm;
	private final SituacaoFilaEspera situacao;
	private final Optional<Instant> ofertaVenceEm;

	public FilaEspera(Optional<FilaEsperaIdentificador> identificador, String comprador, LoteIdentificador lote,
			Instant entradaEm, SituacaoFilaEspera situacao, Optional<Instant> ofertaVenceEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.comprador = Validate.notBlank(comprador, "Comprador da fila de espera em branco");
		this.lote = Objects.requireNonNull(lote);
		this.entradaEm = Objects.requireNonNull(entradaEm);
		this.situacao = Objects.requireNonNull(situacao);
		this.ofertaVenceEm = Objects.requireNonNull(ofertaVenceEm);
		Validate.isTrue(situacao != SituacaoFilaEspera.OFERTADA || ofertaVenceEm.isPresent(),
				"Uma entrada ofertada deve possuir o vencimento da oferta");
	}

	public static FilaEspera entrar(String comprador, LoteIdentificador lote, Instant agora) {
		return new FilaEspera(Optional.empty(), comprador, lote, agora, SituacaoFilaEspera.AGUARDANDO,
				Optional.empty());
	}

	public FilaEspera comIdentificador(FilaEsperaIdentificador novoIdentificador) {
		Objects.requireNonNull(novoIdentificador);

		return new FilaEspera(Optional.of(novoIdentificador), comprador, lote, entradaEm, situacao, ofertaVenceEm);
	}

	public FilaEspera ofertar(Instant agora) {
		Objects.requireNonNull(agora);
		Validate.validState(situacao == SituacaoFilaEspera.AGUARDANDO, NAO_AGUARDA);

		return new FilaEspera(identificador, comprador, lote, entradaEm, SituacaoFilaEspera.OFERTADA,
				Optional.of(agora.plus(OFERTA_PRAZO)));
	}

	public FilaEspera aceitar(Instant agora) {
		Objects.requireNonNull(agora);
		Validate.validState(situacao == SituacaoFilaEspera.OFERTADA, SEM_OFERTA);
		Validate.validState(isOfertaVigente(agora), OFERTA_VENCIDA);

		return new FilaEspera(identificador, comprador, lote, entradaEm, SituacaoFilaEspera.ACEITA, Optional.empty());
	}

	public FilaEspera recusar() {
		Validate.validState(situacao == SituacaoFilaEspera.OFERTADA, SEM_OFERTA);

		return encerrar();
	}

	/**
	 * Desistência do comprador. Vale tanto para quem aguarda quanto para quem já
	 * recebeu uma oferta ainda não aceita.
	 */
	public FilaEspera sair() {
		Validate.validState(isAtiva(), NAO_ATIVA);

		return encerrar();
	}

	public FilaEspera expirarOferta(Instant agora) {
		Objects.requireNonNull(agora);

		if (situacao == SituacaoFilaEspera.ENCERRADA) {
			return this;
		}
		Validate.validState(situacao == SituacaoFilaEspera.OFERTADA, SEM_OFERTA);
		Validate.validState(!isOfertaVigente(agora), OFERTA_VIGENTE);

		return encerrar();
	}

	public boolean isOfertaVigente(Instant agora) {
		Objects.requireNonNull(agora);

		return ofertaVenceEm.map(agora::isBefore).orElse(false);
	}

	public boolean isAtiva() {
		return situacao == SituacaoFilaEspera.AGUARDANDO || situacao == SituacaoFilaEspera.OFERTADA;
	}

	private FilaEspera encerrar() {
		return new FilaEspera(identificador, comprador, lote, entradaEm, SituacaoFilaEspera.ENCERRADA,
				Optional.empty());
	}

	@Override
	public Optional<FilaEsperaIdentificador> getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public LoteIdentificador getLote() {
		return lote;
	}

	public Instant getEntradaEm() {
		return entradaEm;
	}

	public SituacaoFilaEspera getSituacao() {
		return situacao;
	}

	public Optional<Instant> getOfertaVenceEm() {
		return ofertaVenceEm;
	}
}

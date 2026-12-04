package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.Dinheiro;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.Titular;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;

public class PedidoRepositorio extends AgregadoRepositorioAbstrato<PedidoIdentificador, Pedido, Long, PedidoJpa>
		implements IPedidoRepositorio {
	private final IPedidoRepositorioJpa repositorioJpa;

	public PedidoRepositorio(IPedidoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, PedidoServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected PedidoJpa paraJpa(Pedido agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var ingressos = agregado.getIngressos().stream().map(PedidoRepositorio::paraJpa).toList();

		return new PedidoJpa(identificador, agregado.getComprador(), agregado.getEvento().toString(),
				agregado.getCupom().map(CupomCodigo::toString).orElse(null), agregado.getDesconto().getValor(),
				agregado.getCriadoEm(), agregado.getSituacao(), agregado.getFormaPagamento().orElse(null),
				agregado.isCobrancaPixGerada(), ingressos);
	}

	private static PedidoIngressoJpa paraJpa(PedidoIngresso ingresso) {
		return new PedidoIngressoJpa(null, ingresso.getLote().toString(), ingresso.getCategoria().orElse(null),
				ingresso.getPreco().getValor(), ingresso.getTitular().map(Titular::getNome).orElse(null),
				ingresso.getTitular().map(titular -> titular.getContato().toString()).orElse(null),
				ingresso.getCodigoValidacao().map(CodigoValidacao::toString).orElse(null), false);
	}

	@Override
	protected Pedido paraAgregado(PedidoJpa entidadeJpa) {
		Objects.requireNonNull(entidadeJpa);

		var identificador = new PedidoIdentificador(
				Objects.requireNonNull(entidadeJpa.getIdentificador()).toString());
		List<PedidoIngresso> ingressos = entidadeJpa.getIngressos().stream().map(PedidoRepositorio::paraAgregado)
				.toList();

		return new Pedido(Optional.of(identificador), entidadeJpa.getComprador(),
				new EventoIdentificador(entidadeJpa.getEvento()), ingressos,
				Optional.ofNullable(entidadeJpa.getCupom()).map(CupomCodigo::new),
				new Dinheiro(entidadeJpa.getDesconto()), entidadeJpa.getCriadoEm(), entidadeJpa.getSituacao(),
				Optional.ofNullable(entidadeJpa.getFormaPagamento()), entidadeJpa.isCobrancaPixGerada());
	}

	private static PedidoIngresso paraAgregado(PedidoIngressoJpa entidadeJpa) {
		var nome = entidadeJpa.getTitularNome();
		var contato = entidadeJpa.getTitularContato();
		var titular = nome == null || contato == null ? Optional.<Titular>empty()
				: Optional.of(new Titular(nome, new Email(contato)));

		return new PedidoIngresso(new LoteIdentificador(entidadeJpa.getLote()),
				Optional.ofNullable(entidadeJpa.getCategoria()), new Dinheiro(entidadeJpa.getPreco()), titular,
				Optional.ofNullable(entidadeJpa.getCodigoValidacao()).map(CodigoValidacao::new));
	}

	@Override
	protected Long paraIdentificadorJpa(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).orElseThrow(() -> {
			var mensagem = PedidoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(PedidoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public int contarUnidadesComprometidas(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		return repositorioJpa.contarUnidadesComprometidas(lote.toString());
	}

	static BigDecimal valor(Dinheiro dinheiro) {
		return dinheiro.getValor();
	}
}

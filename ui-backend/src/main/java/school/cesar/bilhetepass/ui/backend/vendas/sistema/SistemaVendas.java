package school.cesar.bilhetepass.ui.backend.vendas.sistema;

import java.time.Clock;
import java.util.Objects;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;
import school.cesar.bilhetepass.dominio.vendas.filaespera.spi.IFilaEsperaRepositorio;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.ICategoriaEspecialConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEquipeEntradaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEventoConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IOfertaFilaConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IPedidoRepositorio;

/**
 * Operações de vendas executadas pelo próprio sistema, e não por um usuário:
 * simulação do retorno do gateway de pagamento e expiração de reservas e de
 * ofertas vencidas.
 *
 * Os serviços de domínio são instanciados aqui com a identidade do sistema
 * porque as operações automáticas exigem a autorização de administrador, que o
 * comprador autenticado não possui.
 */
@Component
public class SistemaVendas {
	private static final Logger REGISTRO = LoggerFactory.getLogger(SistemaVendas.class);

	private final IPedidoRepositorio pedidoRepositorio;
	private final IFilaEsperaRepositorio filaEsperaRepositorio;
	private final PedidoServico pedidoServico;
	private final FilaEsperaServico filaEsperaServico;
	private final TransactionTemplate transacao;
	private final Clock relogio;

	public SistemaVendas(IPedidoRepositorio pedidoRepositorio, IFilaEsperaRepositorio filaEsperaRepositorio,
			IEventoConsulta eventoConsulta, ICategoriaEspecialConsulta categoriaEspecialConsulta,
			IOfertaFilaConsulta ofertaFilaConsulta, IEquipeEntradaConsulta equipeEntradaConsulta,
			IContatoUsuarioConsulta contatoUsuarioConsulta, PlatformTransactionManager gerenteTransacao, Clock relogio) {
		this.pedidoRepositorio = Objects.requireNonNull(pedidoRepositorio);
		this.filaEsperaRepositorio = Objects.requireNonNull(filaEsperaRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
		this.transacao = new TransactionTemplate(Objects.requireNonNull(gerenteTransacao));

		var seguranca = new SegurancaSistema();
		this.pedidoServico = new PedidoServico(seguranca, pedidoRepositorio, eventoConsulta,
				categoriaEspecialConsulta, ofertaFilaConsulta, equipeEntradaConsulta, contatoUsuarioConsulta, relogio);
		this.filaEsperaServico = new FilaEsperaServico(seguranca, filaEsperaRepositorio, pedidoRepositorio,
				eventoConsulta, pedidoServico, relogio);
	}

	/** Gateway aprovou o pagamento com cartão. */
	public void aprovarPagamento(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		pedidoServico.aprovarPagamento(pedido);
	}

	/** Gateway recusou o pagamento com cartão. */
	public void recusarPagamento(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		pedidoServico.recusarPagamento(pedido);
	}

	/** Gateway confirmou o recebimento do PIX. */
	public void confirmarPix(PedidoIdentificador pedido) {
		Objects.requireNonNull(pedido);

		pedidoServico.confirmarPix(pedido);
	}

	/** Oferta a vaga devolvida ao lote, por exemplo, por um ingresso cancelado, ao primeiro da fila. */
	public void ofertarVaga(LoteIdentificador lote) {
		Objects.requireNonNull(lote);

		filaEsperaServico.ofertarVaga(lote);
	}

	/**
	 * Expira os pedidos cuja reserva venceu e repassa as vagas liberadas à fila de
	 * espera. Cada pedido é tratado em sua própria transação, de modo que a falha
	 * de um não impede os demais.
	 *
	 * @return quantidade de pedidos expirados
	 */
	public int expirarReservasVencidas() {
		var vencidas = pedidoRepositorio.listarReservasVencidas(relogio.instant());
		var expiradas = 0;
		for (var identificador : vencidas) {
			if (executar("expirar o pedido " + identificador, () -> expirarReserva(identificador))) {
				expiradas++;
			}
		}
		return expiradas;
	}

	private void expirarReserva(PedidoIdentificador identificador) {
		var lotes = pedidoRepositorio.buscarPorIdentificador(identificador).getIngressos().stream()
				.map(ingresso -> ingresso.getLote()).distinct().toList();

		pedidoServico.expirar(identificador);
		lotes.forEach(filaEsperaServico::ofertarVaga);
	}

	/**
	 * Expira as ofertas da fila de espera que venceram sem resposta, passando a
	 * vaga ao próximo da fila.
	 *
	 * @return quantidade de ofertas expiradas
	 */
	public int expirarOfertasVencidas() {
		var vencidas = filaEsperaRepositorio.listarOfertasVencidas(relogio.instant());
		var expiradas = 0;
		for (var identificador : vencidas) {
			if (executar("expirar a oferta " + identificador, () -> filaEsperaServico.expirarOferta(identificador))) {
				expiradas++;
			}
		}
		return expiradas;
	}

	private boolean executar(String descricao, Runnable acao) {
		try {
			transacao.executeWithoutResult(status -> acao.run());
			return true;
		} catch (RuntimeException excecao) {
			REGISTRO.warn("Não foi possível {}: {}", descricao, excecao.getMessage());
			return false;
		}
	}
}

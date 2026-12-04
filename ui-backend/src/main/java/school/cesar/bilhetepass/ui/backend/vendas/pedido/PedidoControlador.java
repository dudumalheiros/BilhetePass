package school.cesar.bilhetepass.ui.backend.vendas.pedido;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IAgregadoRecurso;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.LoteDisponivelProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.ILoteDisponivelConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.SelecaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.Titular;
import school.cesar.bilhetepass.ui.backend.vendas.sistema.SistemaVendas;

@RestController
@RequestMapping(Backend.PREFIXO + "vendas/pedido")
public class PedidoControlador extends
		AgregadoControladorAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes, PedidoProjecao, PedidoConsulta> {
	private final PedidoServico servico;
	private final ILoteDisponivelConsulta loteDisponivelConsulta;
	private final SistemaVendas sistema;

	public PedidoControlador(PedidoServico servico, PedidoAplicacaoServico servicoAplicacao,
			ILoteDisponivelConsulta loteDisponivelConsulta, SistemaVendas sistema) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
		this.loteDisponivelConsulta = Objects.requireNonNull(loteDisponivelConsulta);
		this.sistema = Objects.requireNonNull(sistema);
	}

	@GetMapping("{identificador}/visualizacao")
	public IAgregadoRecurso<Pedido, PedidoAutorizacoes> visualizacao(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return alteracao(identificador);
	}

	@GetMapping("evento/{evento}/lotes")
	public List<LoteDisponivelProjecao> lotes(@PathVariable String evento) {
		Objects.requireNonNull(evento);

		return loteDisponivelConsulta.listarPorEvento(evento);
	}

	@PostMapping("reservar")
	public IdentificadorRecurso reservar(@RequestBody ReservaRecurso recurso) {
		Objects.requireNonNull(recurso);

		var selecoes = recurso.selecoes().stream().map(selecao -> new SelecaoIngresso(
				new LoteIdentificador(selecao.lote()), selecao.quantidade(),
				Optional.ofNullable(selecao.categoria()).filter(categoria -> !categoria.isBlank()))).toList();
		var pedido = servico.reservar(selecoes);

		return new IdentificadorRecurso(pedido.getIdentificador().orElseThrow().toString());
	}

	@PostMapping("{identificador}/titular")
	public void informarTitular(@PathVariable PedidoIdentificador identificador,
			@RequestBody TitularRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.informarTitular(identificador, recurso.ingresso(),
				new Titular(recurso.nome(), new Email(recurso.contato())));
	}

	@PostMapping("{identificador}/cupom")
	public void aplicarCupom(@PathVariable PedidoIdentificador identificador, @RequestBody CupomRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.aplicarCupom(identificador, new CupomCodigo(recurso.codigo()));
	}

	@PostMapping("{identificador}/pagar-cartao")
	public void pagarComCartao(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.pagarComCartao(identificador);
	}

	@PostMapping("{identificador}/gerar-pix")
	public void gerarCobrancaPix(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.gerarCobrancaPix(identificador);
	}

	/*
	 * Simulação do retorno do gateway de pagamento. Em produção o gateway chamaria
	 * um webhook autenticado; aqui o próprio comprador (ou um administrador)
	 * dispara o resultado para que o fluxo possa ser demonstrado de ponta a ponta.
	 */

	@PostMapping("{identificador}/simulacao/cartao-aprovado")
	public void simularCartaoAprovado(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.buscar(identificador);
		sistema.aprovarPagamento(identificador);
	}

	@PostMapping("{identificador}/simulacao/cartao-recusado")
	public void simularCartaoRecusado(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.buscar(identificador);
		sistema.recusarPagamento(identificador);
	}

	@PostMapping("{identificador}/simulacao/pix-confirmado")
	public void simularPixConfirmado(@PathVariable PedidoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.buscar(identificador);
		sistema.confirmarPix(identificador);
	}
}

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

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IAgregadoRecurso;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.IngressoProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.LoteDisponivelProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.IIngressoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.ILoteDisponivelConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.CodigoValidacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.CupomCodigo;
import school.cesar.bilhetepass.dominio.vendas.pedido.Email;
import school.cesar.bilhetepass.dominio.vendas.pedido.EventoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.LoteIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;
import school.cesar.bilhetepass.dominio.vendas.pedido.SelecaoIngresso;
import school.cesar.bilhetepass.dominio.vendas.pedido.Titular;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IEquipeEntradaConsulta;
import school.cesar.bilhetepass.ui.backend.vendas.sistema.SistemaVendas;

@RestController
@RequestMapping(Backend.PREFIXO + "vendas/pedido")
public class PedidoControlador extends
		AgregadoControladorAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes, PedidoProjecao, PedidoConsulta> {
	private final PedidoServico servico;
	private final ILoteDisponivelConsulta loteDisponivelConsulta;
	private final SistemaVendas sistema;
	private final IIngressoConsulta ingressoConsulta;
	private final IEquipeEntradaConsulta equipeEntradaConsulta;
	private final IContatoUsuarioConsulta contatoUsuarioConsulta;
	private final ISegurancaServico segurancaServico;

	public PedidoControlador(PedidoServico servico, PedidoAplicacaoServico servicoAplicacao,
			ILoteDisponivelConsulta loteDisponivelConsulta, SistemaVendas sistema, IIngressoConsulta ingressoConsulta,
			IEquipeEntradaConsulta equipeEntradaConsulta, IContatoUsuarioConsulta contatoUsuarioConsulta,
			ISegurancaServico segurancaServico) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
		this.loteDisponivelConsulta = Objects.requireNonNull(loteDisponivelConsulta);
		this.sistema = Objects.requireNonNull(sistema);
		this.ingressoConsulta = Objects.requireNonNull(ingressoConsulta);
		this.equipeEntradaConsulta = Objects.requireNonNull(equipeEntradaConsulta);
		this.contatoUsuarioConsulta = Objects.requireNonNull(contatoUsuarioConsulta);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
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

	/** Ingressos emitidos que o usuário comprou ou dos quais é titular. */
	@GetMapping("meus-ingressos")
	public List<IngressoProjecao> meusIngressos() {
		var usuario = segurancaServico.getUsuario();

		return ingressoConsulta.listarDoUsuario(usuario,
				contatoUsuarioConsulta.buscarEmail(usuario).map(Email::toString));
	}

	/** Ingressos do evento, para a conferência da equipe de entrada. */
	@GetMapping("evento/{evento}/participantes")
	public List<IngressoProjecao> participantes(@PathVariable String evento) {
		Objects.requireNonNull(evento);

		if (!equipeEntradaConsulta.integraEquipe(segurancaServico.getUsuario(), new EventoIdentificador(evento))) {
			throw new NaoAutorizadoExcecao(PedidoServico.EQUIPE_DO_EVENTO);
		}
		return ingressoConsulta.listarDoEvento(evento);
	}

	@GetMapping("{identificador}/ingressos/{ingresso}")
	public IngressoRecurso ingresso(@PathVariable PedidoIdentificador identificador, @PathVariable int ingresso) {
		Objects.requireNonNull(identificador);

		return IngressoRecurso.de(ingresso, servico.consultarIngresso(identificador, ingresso));
	}

	@PostMapping("{identificador}/ingressos/{ingresso}/corrigir-titular")
	public void corrigirTitular(@PathVariable PedidoIdentificador identificador, @PathVariable int ingresso,
			@RequestBody NovoTitularRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.corrigirTitular(identificador, ingresso, new Titular(recurso.nome(), new Email(recurso.contato())));
	}

	@PostMapping("{identificador}/ingressos/{ingresso}/transferir")
	public void transferirIngresso(@PathVariable PedidoIdentificador identificador, @PathVariable int ingresso,
			@RequestBody NovoTitularRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.transferirIngresso(identificador, ingresso,
				new Titular(recurso.nome(), new Email(recurso.contato())));
	}

	/**
	 * Cancela o ingresso e oferece a unidade devolvida ao primeiro da fila de
	 * espera do lote, se houver.
	 */
	@PostMapping("{identificador}/ingressos/{ingresso}/cancelar")
	public void cancelarIngresso(@PathVariable PedidoIdentificador identificador, @PathVariable int ingresso) {
		Objects.requireNonNull(identificador);

		var pedido = servico.cancelarIngresso(identificador, ingresso);
		sistema.ofertarVaga(pedido.getIngressos().get(ingresso - 1).getLote());
	}

	@PostMapping("checkin")
	public LeituraRecurso registrarCheckin(@RequestBody CodigoRecurso recurso) {
		Objects.requireNonNull(recurso);

		return LeituraRecurso.de(servico.registrarCheckin(new CodigoValidacao(recurso.codigo())));
	}

	@PostMapping("checkin/reverter")
	public void reverterCheckin(@RequestBody ReversaoRecurso recurso) {
		Objects.requireNonNull(recurso);

		servico.reverterCheckin(new CodigoValidacao(recurso.codigo()), recurso.confirmado());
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

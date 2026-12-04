package school.cesar.bilhetepass.aplicacao.vendas.pedido;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.IPedidoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoIdentificador;
import school.cesar.bilhetepass.dominio.vendas.pedido.PedidoServico;

public final class PedidoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<PedidoIdentificador, Pedido, PedidoAutorizacoes, PedidoProjecao, PedidoConsulta> {
	private final ISegurancaServico segurancaServico;

	public PedidoAplicacaoServico(IPedidoAplicacaoRepositorio repositorio, PedidoServico servico,
			ISegurancaServico segurancaServico) {
		super(repositorio, servico);

		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/**
	 * Quem não é administrador só enxerga os próprios pedidos, qualquer que seja o
	 * comprador informado na consulta.
	 */
	@Override
	public IConsultaResultado<PedidoProjecao> pesquisar(PedidoConsulta consulta) {
		Objects.requireNonNull(consulta);

		if (segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			return super.pesquisar(consulta);
		}
		return super.pesquisar(consulta.restritaAoComprador(segurancaServico.getUsuario()));
	}
}

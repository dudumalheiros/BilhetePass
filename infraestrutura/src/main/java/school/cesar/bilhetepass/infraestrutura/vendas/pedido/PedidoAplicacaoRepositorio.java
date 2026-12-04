package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoOrdenacao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.PedidoProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.pedido.spi.IPedidoAplicacaoRepositorio;

public class PedidoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<PedidoProjecao, PedidoOrdenacao, PedidoConsulta>
		implements IPedidoAplicacaoRepositorio {
	private final IPedidoRepositorioJpa repositorioJpa;

	public PedidoAplicacaoRepositorio(IPedidoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<PedidoProjecao> pesquisar(PedidoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(consulta.getComprador().orElse(null), consulta.getEvento().orElse(null),
				consulta.getSituacao().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(PedidoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case IDENTIFICADOR -> "identificador";
			case COMPRADOR -> "comprador";
			case EVENTO -> "evento";
			case SITUACAO -> "situacao";
			case CRIADO_EM -> "criadoEm";
		};
	}
}

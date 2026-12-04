package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoOrdenacao;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoProjecao;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.spi.IChamadoAplicacaoRepositorio;

public class ChamadoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ChamadoProjecao, ChamadoOrdenacao, ChamadoConsulta>
		implements IChamadoAplicacaoRepositorio {
	private final IChamadoRepositorioJpa repositorioJpa;

	public ChamadoAplicacaoRepositorio(IChamadoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<ChamadoProjecao> pesquisar(ChamadoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(paraLike(consulta.getComprador()), consulta.getTipo().orElse(null),
				consulta.getSituacao().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ChamadoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case IDENTIFICADOR -> "identificador";
			case COMPRADOR -> "comprador";
			case TIPO -> "tipo";
			case SITUACAO -> "situacao";
			case ABERTO_EM -> "abertoEm";
		};
	}
}

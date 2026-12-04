package school.cesar.bilhetepass.infraestrutura.vendas.filaespera;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaOrdenacao;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaProjecao;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.spi.IFilaEsperaAplicacaoRepositorio;

public class FilaEsperaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<FilaEsperaProjecao, FilaEsperaOrdenacao, FilaEsperaConsulta>
		implements IFilaEsperaAplicacaoRepositorio {
	private final IFilaEsperaRepositorioJpa repositorioJpa;

	public FilaEsperaAplicacaoRepositorio(IFilaEsperaRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<FilaEsperaProjecao> pesquisar(FilaEsperaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(consulta.getComprador().orElse(null), consulta.getLote().orElse(null),
				consulta.getSituacao().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(FilaEsperaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case IDENTIFICADOR -> "identificador";
			case COMPRADOR -> "comprador";
			case LOTE -> "lote";
			case ENTRADA_EM -> "entradaEm";
			case SITUACAO -> "situacao";
		};
	}
}

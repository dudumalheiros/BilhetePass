package school.cesar.bilhetepass.infraestrutura.eventos.patrocinador;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorOrdenacao;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.spi.IPatrocinadorAplicacaoRepositorio;

public class PatrocinadorAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<PatrocinadorProjecao, PatrocinadorOrdenacao, PatrocinadorConsulta>
		implements IPatrocinadorAplicacaoRepositorio {
	private final IPatrocinadorRepositorioJpa repositorioJpa;

	public PatrocinadorAplicacaoRepositorio(IPatrocinadorRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected Page<PatrocinadorProjecao> pesquisar(PatrocinadorConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		return repositorioJpa.pesquisar(paraLike(consulta.getNome()), consulta.getCota().orElse(null),
				consulta.getAtivo().orElse(null), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(PatrocinadorOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
			case NOME_FANTASIA -> "nomeFantasia";
			case COTA -> "cota";
		};
	}
}

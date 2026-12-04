package school.cesar.bilhetepass.aplicacao.vendas.filaespera;

import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.spi.IFilaEsperaAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaAutorizacoes;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaServico;

public final class FilaEsperaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<FilaEsperaIdentificador, FilaEspera, FilaEsperaAutorizacoes, FilaEsperaProjecao, FilaEsperaConsulta> {
	private final ISegurancaServico segurancaServico;

	public FilaEsperaAplicacaoServico(IFilaEsperaAplicacaoRepositorio repositorio, FilaEsperaServico servico,
			ISegurancaServico segurancaServico) {
		super(repositorio, servico);

		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/**
	 * Quem não é administrador só enxerga as próprias entradas na fila.
	 */
	@Override
	public IConsultaResultado<FilaEsperaProjecao> pesquisar(FilaEsperaConsulta consulta) {
		Objects.requireNonNull(consulta);

		if (segurancaServico.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())) {
			return super.pesquisar(consulta);
		}
		return super.pesquisar(consulta.restritaAoComprador(segurancaServico.getUsuario()));
	}
}

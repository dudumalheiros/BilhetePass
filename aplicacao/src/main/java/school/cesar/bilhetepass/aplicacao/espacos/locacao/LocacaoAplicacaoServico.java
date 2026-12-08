package school.cesar.bilhetepass.aplicacao.espacos.locacao;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.spi.ILocacaoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoIdentificador;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoServico;

public final class LocacaoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<LocacaoIdentificador, Locacao,
		AgregadoAutorizacoes<Locacao>, LocacaoProjecao, LocacaoConsulta> {
	public LocacaoAplicacaoServico(ILocacaoAplicacaoRepositorio repositorio, LocacaoServico servico) {
		super(repositorio, servico);
	}
}

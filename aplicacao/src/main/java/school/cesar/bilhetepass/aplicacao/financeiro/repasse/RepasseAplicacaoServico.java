package school.cesar.bilhetepass.aplicacao.financeiro.repasse;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.spi.IRepasseAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseIdentificador;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseServico;

public final class RepasseAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<RepasseIdentificador, Repasse,
		AgregadoAutorizacoes<Repasse>, RepasseProjecao, RepasseConsulta> {
	public RepasseAplicacaoServico(IRepasseAplicacaoRepositorio repositorio, RepasseServico servico) {
		super(repositorio, servico);
	}
}

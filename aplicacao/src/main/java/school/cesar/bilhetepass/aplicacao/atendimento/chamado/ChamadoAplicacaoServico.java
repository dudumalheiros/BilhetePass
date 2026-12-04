package school.cesar.bilhetepass.aplicacao.atendimento.chamado;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.spi.IChamadoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoAutorizacoes;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoServico;

public final class ChamadoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ChamadoIdentificador, Chamado, ChamadoAutorizacoes, ChamadoProjecao, ChamadoConsulta> {
	public ChamadoAplicacaoServico(IChamadoAplicacaoRepositorio repositorio, ChamadoServico servico) {
		super(repositorio, servico);
	}
}

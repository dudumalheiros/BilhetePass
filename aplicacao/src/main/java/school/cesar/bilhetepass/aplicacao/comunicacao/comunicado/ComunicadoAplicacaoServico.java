package school.cesar.bilhetepass.aplicacao.comunicacao.comunicado;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.spi.IComunicadoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoIdentificador;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoServico;

public final class ComunicadoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<ComunicadoIdentificador,
		Comunicado, AgregadoAutorizacoes<Comunicado>, ComunicadoProjecao, ComunicadoConsulta> {
	public ComunicadoAplicacaoServico(IComunicadoAplicacaoRepositorio repositorio, ComunicadoServico servico) {
		super(repositorio, servico);
	}
}

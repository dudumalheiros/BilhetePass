package school.cesar.bilhetepass.aplicacao.comunidade.denuncia;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.comunidade.denuncia.spi.IDenunciaAplicacaoRepositorio;

public final class DenunciaAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<
		DenunciaIdentificador, Denuncia, AgregadoAutorizacoes<Denuncia>, DenunciaProjecao, DenunciaConsulta> {
	public DenunciaAplicacaoServico(IDenunciaAplicacaoRepositorio repositorio, DenunciaServico servico) {
		super(repositorio, servico);
	}
}

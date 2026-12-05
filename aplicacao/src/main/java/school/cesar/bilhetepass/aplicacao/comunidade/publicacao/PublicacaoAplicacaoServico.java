package school.cesar.bilhetepass.aplicacao.comunidade.publicacao;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.spi.IPublicacaoAplicacaoRepositorio;

public final class PublicacaoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<
		PublicacaoIdentificador, Publicacao, AgregadoAutorizacoes<Publicacao>, PublicacaoProjecao, PublicacaoConsulta> {
	public PublicacaoAplicacaoServico(IPublicacaoAplicacaoRepositorio repositorio, PublicacaoServico servico) {
		super(repositorio, servico);
	}
}

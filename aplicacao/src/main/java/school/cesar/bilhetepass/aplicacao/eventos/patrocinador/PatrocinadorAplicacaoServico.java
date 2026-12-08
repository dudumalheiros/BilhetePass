package school.cesar.bilhetepass.aplicacao.eventos.patrocinador;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.spi.IPatrocinadorAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorServico;

public final class PatrocinadorAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<PatrocinadorIdentificador, Patrocinador, AgregadoAutorizacoes<Patrocinador>, PatrocinadorProjecao, PatrocinadorConsulta> {
	public PatrocinadorAplicacaoServico(IPatrocinadorAplicacaoRepositorio repositorio, PatrocinadorServico servico) {
		super(repositorio, servico);
	}
}

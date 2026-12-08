package school.cesar.bilhetepass.aplicacao.eventos.patrocinador.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorProjecao;

public interface IPatrocinadorAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<PatrocinadorProjecao, PatrocinadorConsulta> {
}

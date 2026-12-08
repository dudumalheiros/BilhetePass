package school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoConsulta;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoProjecao;

public interface IComunicadoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ComunicadoProjecao, ComunicadoConsulta> {
}

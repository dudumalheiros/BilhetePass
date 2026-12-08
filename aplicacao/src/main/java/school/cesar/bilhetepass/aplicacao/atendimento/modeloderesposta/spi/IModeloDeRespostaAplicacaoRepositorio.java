package school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaProjecao;

public interface IModeloDeRespostaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<ModeloDeRespostaProjecao, ModeloDeRespostaConsulta> {
}

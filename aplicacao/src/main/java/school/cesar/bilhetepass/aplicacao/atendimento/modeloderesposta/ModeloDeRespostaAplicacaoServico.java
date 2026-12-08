package school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.spi.IModeloDeRespostaAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaServico;

public final class ModeloDeRespostaAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<ModeloDeRespostaIdentificador, ModeloDeResposta, AgregadoAutorizacoes<ModeloDeResposta>, ModeloDeRespostaProjecao, ModeloDeRespostaConsulta> {
	public ModeloDeRespostaAplicacaoServico(IModeloDeRespostaAplicacaoRepositorio repositorio,
			ModeloDeRespostaServico servico) {
		super(repositorio, servico);
	}
}

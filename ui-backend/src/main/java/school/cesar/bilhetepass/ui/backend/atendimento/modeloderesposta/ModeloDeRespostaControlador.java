package school.cesar.bilhetepass.ui.backend.atendimento.modeloderesposta;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaProjecao;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaServico;

@RestController
@RequestMapping(Backend.PREFIXO + "atendimento/modelo-de-resposta")
public class ModeloDeRespostaControlador extends
		AgregadoControladorAbstrato<ModeloDeRespostaIdentificador, ModeloDeResposta, AgregadoAutorizacoes<ModeloDeResposta>, ModeloDeRespostaProjecao, ModeloDeRespostaConsulta> {
	public ModeloDeRespostaControlador(ModeloDeRespostaServico servico,
			ModeloDeRespostaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
	}
}

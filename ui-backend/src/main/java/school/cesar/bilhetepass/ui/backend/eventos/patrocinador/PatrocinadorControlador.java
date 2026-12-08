package school.cesar.bilhetepass.ui.backend.eventos.patrocinador;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorProjecao;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorServico;

@RestController
@RequestMapping(Backend.PREFIXO + "eventos/patrocinador")
public class PatrocinadorControlador extends
		AgregadoControladorAbstrato<PatrocinadorIdentificador, Patrocinador, AgregadoAutorizacoes<Patrocinador>, PatrocinadorProjecao, PatrocinadorConsulta> {
	public PatrocinadorControlador(PatrocinadorServico servico, PatrocinadorAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
	}
}

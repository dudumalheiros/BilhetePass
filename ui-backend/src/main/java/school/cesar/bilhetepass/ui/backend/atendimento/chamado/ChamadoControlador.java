package school.cesar.bilhetepass.ui.backend.atendimento.chamado;

import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import dev.sauloaraujo.d5.framework.ui.IAgregadoRecurso;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoProjecao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.Chamado;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoAutorizacoes;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.chamado.ChamadoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "atendimento/chamado")
public class ChamadoControlador extends
		AgregadoControladorAbstrato<ChamadoIdentificador, Chamado, ChamadoAutorizacoes, ChamadoProjecao, ChamadoConsulta> {
	private final ChamadoServico servico;

	public ChamadoControlador(ChamadoServico servico, ChamadoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("{identificador}/visualizacao")
	public IAgregadoRecurso<Chamado, ChamadoAutorizacoes> visualizacao(
			@PathVariable ChamadoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return alteracao(identificador);
	}

	@PostMapping("abrir")
	public void abrir(@RequestBody AberturaRecurso recurso) {
		Objects.requireNonNull(recurso);

		servico.abrir(recurso.identificador(), recurso.pedido(), recurso.assunto(), recurso.tipo(), recurso.getMotivo(),
				recurso.texto());
	}

	@PostMapping("{identificador}/responder")
	public void responder(@PathVariable ChamadoIdentificador identificador, @RequestBody TextoRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.responder(identificador, recurso.texto());
	}

	@PostMapping("{identificador}/encerrar")
	public void encerrar(@PathVariable ChamadoIdentificador identificador, @RequestBody TextoRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.encerrar(identificador, recurso.texto());
	}

	@PostMapping("{identificador}/aprovar-reembolso")
	public void aprovarReembolso(@PathVariable ChamadoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.aprovarReembolso(identificador);
	}

	@PostMapping("{identificador}/recusar-reembolso")
	public void recusarReembolso(@PathVariable ChamadoIdentificador identificador,
			@RequestBody TextoRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.recusarReembolso(identificador, recurso.texto());
	}
}
